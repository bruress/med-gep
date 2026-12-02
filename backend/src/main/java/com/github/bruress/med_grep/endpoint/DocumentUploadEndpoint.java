package com.github.bruress.med_grep.endpoint;

import com.github.bruress.med_grep.service.DocumentValidationService;
import com.github.bruress.med_grep.service.ElasticsearchStorageService;
import com.github.bruress.med_grep.service.XmlToJsonService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Source;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.springframework.xml.transform.StringSource;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

@Endpoint
public class DocumentUploadEndpoint {

    private final DocumentValidationService documentValidationService;
    private final XmlToJsonService xmlToJsonService;
    private final ElasticsearchStorageService elasticsearchStorageService;

    public DocumentUploadEndpoint(DocumentValidationService documentValidationService,
                                  XmlToJsonService xmlToJsonService,
                                  ElasticsearchStorageService elasticsearchStorageService) {
        this.documentValidationService = documentValidationService;
        this.xmlToJsonService = xmlToJsonService;
        this.elasticsearchStorageService = elasticsearchStorageService;
    }

    @Value("${spring.storage.path}")
    private String storagePath;

    private static final Logger log =
            LoggerFactory.getLogger(DocumentUploadEndpoint.class); // получаем логгер нашего класса

    // имя для SOAP-запроса
    private static final String NAMESPACE_URI =
            "http://med-grep.example.com/document";

    // если .xml веутри soap:Body соответсвтует, то вызывается upload
    @PayloadRoot(
            namespace = NAMESPACE_URI,
            localPart = "uploadDocumentRequest"
    )
    @ResponsePayload
    // возвращаем xml-ответ soap; получаем xml с путем
    public Source upload(@RequestPayload Element request) {
        try {
            Path allowedDirectory = Path.of(storagePath).toRealPath(); // где разрешено искать файлы
            String requestedPath = getRequiredValue(request, "filePath"); // ищем путь из xml
            Path file = Path.of(requestedPath).toRealPath(); // получаем реальный путь

            if (!file.startsWith(allowedDirectory)) {
                return response("ERROR", "Путь должен указывать на хранилище");
            }

            if (!Files.isRegularFile(file)) {
                return response("ERROR", "По указанному пути нет файла");
            }

            byte[] fileContent = Files.readAllBytes(file);  // читаем файл один раз!!!

            if (fileContent.length == 0) {
                return response("ERROR", "Файл пустой");
            }

            Document document = parseXml(fileContent);

            try {
                documentValidationService.validate(document);
            } catch (Exception exception) {
                log.warn("Отсутствуют обязательных данные XML", exception);
                return response("ERROR", exception.getMessage());
            }

            String json = xmlToJsonService.convert(fileContent);
            String elasticId = elasticsearchStorageService.save(json);

            log.info("XML-файл {} сохранён в Elasticsearch с ID {}", file, elasticId);

            return response("SAVED", "Документ сохранён в Elasticsearch. ID: " + elasticId);

        } catch (Exception exception) {
            log.error("Ошибка обработки файла", exception);
            return response("ERROR", "Файл не удалось обработать");
        }
    }

    // универсальный метод для поиска необходимых полей
    private static String getRequiredValue(Element request, String name) throws Exception {
        NodeList nodes = request.getElementsByTagNameNS(NAMESPACE_URI, name); // ищем поле

        if (nodes.getLength() == 0) {
            throw new Exception("Поле отсутствует: " + name);
        }

        String value = nodes.item(0).getTextContent().trim();

        if (value.length() == 0) {
            throw new Exception("Поле пустое: " + name);
        }

        return value;
    }

    // защита от XXE-уязвимостей + парсинг
    private static Document parseXml(byte[] fileContent) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance(); // настраиваем для парсера "песочницу"

        factory.setNamespaceAware(true); // привязка к namespace
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true); // полный запрет DOCTYPE

        return factory.newDocumentBuilder().parse(new ByteArrayInputStream(fileContent)); // разбираем .xml
    }

    private static Source response(String status, String message) {
        return new StringSource("""
                <uploadDocumentResponse
                        xmlns="http://med-grep.example.com/document">
                    <status>%s</status>
                    <message>%s</message>
                </uploadDocumentResponse>
                """.formatted(status, message));
    }
}
