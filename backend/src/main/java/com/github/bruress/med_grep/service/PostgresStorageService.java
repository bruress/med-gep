package com.github.bruress.med_grep.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.github.bruress.med_grep.entity.Case;
import com.github.bruress.med_grep.entity.Cct;
import com.github.bruress.med_grep.entity.ClosureReason;
import com.github.bruress.med_grep.entity.Document;
import com.github.bruress.med_grep.entity.ElasticsearchDocument;
import com.github.bruress.med_grep.entity.HealthTest;
import com.github.bruress.med_grep.entity.Hepatit;
import com.github.bruress.med_grep.entity.MedicalInstitution;
import com.github.bruress.med_grep.entity.Patient;
import com.github.bruress.med_grep.entity.Solution;
import com.github.bruress.med_grep.entity.Template;
import com.github.bruress.med_grep.entity.Test;
import com.github.bruress.med_grep.entity.TestResult;
import com.github.bruress.med_grep.repository.CaseRepository;
import com.github.bruress.med_grep.repository.CctRepository;
import com.github.bruress.med_grep.repository.ClosureReasonRepository;
import com.github.bruress.med_grep.repository.DocumentRepository;
import com.github.bruress.med_grep.repository.ElasticsearchDocumentRepository;
import com.github.bruress.med_grep.repository.HealthTestRepository;
import com.github.bruress.med_grep.repository.HepatitRepository;
import com.github.bruress.med_grep.repository.MedicalInstitutionRepository;
import com.github.bruress.med_grep.repository.PatientRepository;
import com.github.bruress.med_grep.repository.SolutionRepository;
import com.github.bruress.med_grep.repository.TemplateRepository;
import com.github.bruress.med_grep.repository.TestRepository;
import com.github.bruress.med_grep.repository.TestResultRepository;
import com.github.bruress.med_grep.service.CaseDeterminationService.DeterminationResult;
import com.github.bruress.med_grep.service.ParseService.ParsedData;

@Service
public class PostgresStorageService {

    private final PatientRepository patientRepository;
    private final HepatitRepository hepatitRepository;
    private final ClosureReasonRepository closureReasonRepository;
    private final CctRepository cctRepository;
    private final TemplateRepository templateRepository;
    private final ElasticsearchDocumentRepository elasticsearchDocumentRepository;
    private final MedicalInstitutionRepository medicalInstitutionRepository;
    private final DocumentRepository documentRepository;
    private final CaseRepository caseRepository;
    private final TestRepository testRepository;
    private final TestResultRepository testResultRepository;
    private final HealthTestRepository healthTestRepository;
    private final SolutionRepository solutionRepository;

    public PostgresStorageService(PatientRepository patientRepository, HepatitRepository hepatitRepository,
                                  ClosureReasonRepository closureReasonRepository, CctRepository cctRepository,
                                  TemplateRepository templateRepository,
                                  ElasticsearchDocumentRepository elasticsearchDocumentRepository,
                                  MedicalInstitutionRepository medicalInstitutionRepository,
                                  DocumentRepository documentRepository, CaseRepository caseRepository,
                                  TestRepository testRepository, TestResultRepository testResultRepository,
                                  HealthTestRepository healthTestRepository, SolutionRepository solutionRepository) {
        this.patientRepository = patientRepository;
        this.hepatitRepository = hepatitRepository;
        this.closureReasonRepository = closureReasonRepository;
        this.cctRepository = cctRepository;
        this.templateRepository = templateRepository;
        this.elasticsearchDocumentRepository = elasticsearchDocumentRepository;
        this.medicalInstitutionRepository = medicalInstitutionRepository;
        this.documentRepository = documentRepository;
        this.caseRepository = caseRepository;
        this.testRepository = testRepository;
        this.testResultRepository = testResultRepository;
        this.healthTestRepository = healthTestRepository;
        this.solutionRepository = solutionRepository;
    }

    @Transactional
    public Document save(ParsedData data, String elasticJsonId, DeterminationResult determination) {
        if (data == null) {
            throw new IllegalArgumentException("Нет данных документа");
        }
        String documentXmlId = required(data.documentXmlId(), "documentXmlId");
        required(elasticJsonId, "elasticJsonId");

        Patient patient = findPatient(data);
        Template template = findTemplate(data);
        MedicalInstitution institution = findInstitution(data);
        ElasticsearchDocument elastic = elasticsearchDocumentRepository.findByElasticJsonId(elasticJsonId)
                .orElseGet(() -> elasticsearchDocumentRepository.save(new ElasticsearchDocument(elasticJsonId)));

        Document document = documentRepository.save(new Document(documentXmlId, patient, template, elastic,
                institution, date(data.creationDate(), "creationDate"), date(data.visitDate(), "visitDate"),
                data.uidVersion(), data.isRecovered(), data.isMainDiagnosis()));

        Case caseRecord = null;
        if (!blank(data.hepatitisCode())) {
            caseRecord = saveCaseData(data, determination, patient);
        }
        if (!blank(data.testName()) || !blank(data.testResult()) || !blank(data.testDate())) {
            saveTest(data, document, caseRecord, institution);
        }
        saveSolution(data, determination, document, caseRecord);
        return document;
    }

    private Patient findPatient(ParsedData data) {
        String patientXmlId = required(data.patientXmlId(), "patientXmlId");
        return patientRepository.findByPatientXmlId(patientXmlId)
                .orElseGet(() -> patientRepository.save(new Patient(patientXmlId, data.patientName(),
                        data.patientSnils(), data.patientOms())));
    }

    private Template findTemplate(ParsedData data) {
        String templateXmlId = required(data.templateXmlId(), "templateXmlId");
        Template template = templateRepository.findByTemplateXmlId(templateXmlId).orElse(null);
        if (template == null) {
            Cct cct = findCct(data);
            template = templateRepository.save(new Template(cct, templateXmlId,
                    data.templateName(), data.templateVersion()));
        }
        return template;
    }

    private MedicalInstitution findInstitution(ParsedData data) {
        String institutionCode = data.institutionXmlCode();
        if (blank(institutionCode)) {
            return medicalInstitutionRepository.save(new MedicalInstitution(
                    data.institutionName(), null, data.institutionIsOutpatient()));
        }
        return medicalInstitutionRepository.findByInstitutionXmlCode(institutionCode)
                .orElseGet(() -> medicalInstitutionRepository.save(new MedicalInstitution(
                        data.institutionName(), institutionCode, data.institutionIsOutpatient())));
    }

    private void saveSolution(ParsedData data, DeterminationResult determination,
                              Document document, Case caseRecord) {
        boolean hasSolution = !blank(data.solutionAction()) || !blank(data.solutionExplanation());
        if (!hasSolution && determination == null) {
            return;
        }
        if (caseRecord == null) {
            throw new IllegalArgumentException("Для решения нужен случай с кодом гепатита");
        }
        if (hasSolution) {
            solutionRepository.save(new Solution(document, caseRecord, data.solutionAction(),
                    data.solutionExplanation()));
        } else if (!blank(determination.explanation())) {
            solutionRepository.save(new Solution(document, caseRecord, determination.hepatitStatus(),
                    determination.explanation()));
        }
    }

    private Cct findCct(ParsedData data) {
        return cctRepository.findByCode(code(data.cctCode()))
                .orElseThrow(() -> new IllegalArgumentException("CCT не найден: " + data.cctCode()));
    }

    private Case saveCaseData(ParsedData data, DeterminationResult determination, Patient patient) {
        Hepatit hepatit = hepatitRepository.findByCode(data.hepatitisCode())
                .orElseThrow(() -> new IllegalArgumentException("Гепатит не найден: " + data.hepatitisCode()));

        Boolean confirmed = data.isConfirmed();
        if (determination != null) {
            if ("error".equals(determination.result())) {
                throw new IllegalArgumentException(determination.message());
            }
            if ("Подтвержден".equals(determination.hepatitStatus())) {
                confirmed = true;
            } else if ("Не подтвержден".equals(determination.hepatitStatus())) {
                confirmed = false;
            } else if (confirmed == null) {
                throw new IllegalArgumentException("Нельзя записать неопределенную подтвержденность случая");
            }
        }
        if (data.isPrimary() == null || data.isOpen() == null || confirmed == null) {
            throw new IllegalArgumentException("Для случая нужны isPrimary, isOpen и isConfirmed");
        }

        ClosureReason reason = null;
        if (!blank(data.closureReason())) {
            reason = closureReasonRepository.findByReason(data.closureReason())
                    .orElseThrow(() -> new IllegalArgumentException("Причина закрытия не найдена: " + data.closureReason()));
        }

        return caseRepository.save(new Case(patient, hepatit, data.isPrimary(), reason, data.isOpen(),
                confirmed, date(data.firstVisitDate(), "firstVisitDate"),
                optionalDate(data.detectionDate(), "detectionDate"),
                optionalDate(data.closureDate(), "closureDate")));
    }

    private void saveTest(ParsedData data, Document document, Case caseRecord,
                          MedicalInstitution institution) {
        Test test = testRepository.findByName(required(data.testName(), "testName"))
                .orElseThrow(() -> new IllegalArgumentException("Исследование не найдено: " + data.testName()));
        TestResult result = testResultRepository.findByResult(required(data.testResult(), "testResult"))
                .orElseThrow(() -> new IllegalArgumentException("Результат не найден: " + data.testResult()));
        healthTestRepository.save(new HealthTest(document, caseRecord, test, result, institution,
                date(data.testDate(), "testDate")));
    }

    private static String required(String value, String field) {
        if (blank(value)) {
            throw new IllegalArgumentException("Не заполнено поле " + field);
        }
        return value;
    }

    private static int code(String value) {
        try {
            return Integer.parseInt(required(value, "cctCode"));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Неверный код CCT: " + value, e);
        }
    }

    private static LocalDateTime date(String value, String field) {
        required(value, field);
        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException e) {
            try {
                return OffsetDateTime.parse(value).toLocalDateTime();
            } catch (DateTimeParseException ignored) {
                try {
                    return LocalDate.parse(value).atStartOfDay();
                } catch (DateTimeParseException invalid) {
                    throw new IllegalArgumentException("Неверная дата " + field + ": " + value, invalid);
                }
            }
        }
    }

    private static LocalDateTime optionalDate(String value, String field) {
        return blank(value) ? null : date(value, field);
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
