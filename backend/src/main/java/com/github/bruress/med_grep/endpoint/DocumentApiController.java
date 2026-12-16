package com.github.bruress.med_grep.endpoint;

import java.io.ByteArrayInputStream;
import java.util.List;

import javax.xml.parsers.DocumentBuilderFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.github.bruress.med_grep.service.DocumentValidationService;
import com.github.bruress.med_grep.service.ElasticsearchStorageService;
import com.github.bruress.med_grep.service.ParseService;
import com.github.bruress.med_grep.service.PostgresStorageService;
import com.github.bruress.med_grep.service.XmlToJsonService;

@RestController
@RequestMapping("/api/documents")
public class DocumentApiController {

    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private DocumentValidationService validationService;
    @Autowired private XmlToJsonService xmlToJsonService;
    @Autowired private ParseService parseService;
    @Autowired private ElasticsearchStorageService elasticsearchStorageService;
    @Autowired private PostgresStorageService postgresStorageService;

    public record DocumentRow(Integer id, String name, String patientName, String processedAt,
                              Integer cctCode, String diagnosisCode, Boolean confirmed) {}

    public record ApiMessage(String message) {}

    @GetMapping
    public List<DocumentRow> list() {
        return jdbcTemplate.query("""
                SELECT d.document_id, t.template_name, p.patient_name, d.update_date,
                       cct.code, h.code AS diagnosis_code, ca.is_confirmed
                FROM documents d
                JOIN patients p ON p.patient_id = d.patient_id
                JOIN templates t ON t.template_id = d.template_id
                JOIN ccts cct ON cct.cct_id = t.cct_id
                LEFT JOIN solutions s ON s.solution_id = (
                    SELECT MAX(solution_id) FROM solutions WHERE document_id = d.document_id
                )
                LEFT JOIN cases ca ON ca.case_id = s.case_id
                LEFT JOIN hepatits h ON h.hepatit_id = ca.hepatit_id
                ORDER BY d.update_date DESC, d.document_id DESC
                """, (rs, rowNum) -> new DocumentRow(
                rs.getInt("document_id"), rs.getString("template_name"), rs.getString("patient_name"),
                rs.getTimestamp("update_date").toLocalDateTime().toString(),
                rs.getObject("code", Integer.class), rs.getString("diagnosis_code"),
                rs.getObject("is_confirmed", Boolean.class)));
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<ApiMessage> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(new ApiMessage("Файл пустой"));
        }
        try {
            byte[] xml = file.getBytes();
            validateXml(xml);

            String json = xmlToJsonService.convert(xml);
            ParseService.ParsedData data = parseService.parse(json);
            checkRequiredData(data);
            String elasticId = elasticsearchStorageService.save(json);
            postgresStorageService.save(data, elasticId, null);
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiMessage("Документ загружен"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiMessage(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiMessage("Не удалось загрузить документ"));
        }
    }

    private void validateXml(byte[] xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        try {
            validationService.validate(factory.newDocumentBuilder().parse(new ByteArrayInputStream(xml)));
        } catch (Exception e) {
            throw new IllegalArgumentException("Некорректный XML: " + e.getMessage(), e);
        }
    }

    private void checkRequiredData(ParseService.ParsedData data) {
        if (data.documentXmlId() == null || data.patientXmlId() == null || data.templateXmlId() == null
                || data.cctCode() == null || data.creationDate() == null || data.visitDate() == null) {
            throw new IllegalArgumentException("В XML не хватает данных для сохранения документа: ID документа, пациента, шаблона, CCT или даты");
        }
        if (data.hepatitisCode() != null && (data.isPrimary() == null || data.isOpen() == null
                || data.isConfirmed() == null || data.firstVisitDate() == null)) {
            throw new IllegalArgumentException("В XML не хватает данных для сохранения случая гепатита");
        }
    }
}
