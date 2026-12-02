package com.github.bruress.med_grep.service;

import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

@Service
public class DocumentValidationService {

    private static final String TEMPLATE_NAMESPACE = "http://schemas.oceanehr.com/templates";
    private static final String RM_NAMESPACE = "http://schemas.openehr.org/v1";

    public void validate(Document document) throws Exception {
        String patientId = getValue(document, "ИД_пациента", "id");
        if (patientId.length() == 0) {
            throw new Exception("Поле отсутствует или пустое: ИД_пациента");
        }

        String diagnosisCode = getValue(document, "Код_по_МКБ_10", "code_string");
        String diagnosisText = getValue(document, "Развернутый_клинический_диагноз", "value");

        if (diagnosisCode.length() == 0 && diagnosisText.length() == 0) {
            throw new Exception("Поле отсутствует или пустое: код и текст диагноза");
        }
    }

    private String getValue(Document document, String fieldName, String valueName) {
        NodeList fields = document.getElementsByTagNameNS(TEMPLATE_NAMESPACE, fieldName);

        if (fields.getLength() == 0) {
            return "";
        }

        Element field = (Element) fields.item(0);
        NodeList values = field.getElementsByTagNameNS(RM_NAMESPACE, valueName).item(0).getTextContent().trim();

        if (values.getLength() == 0) {
            return "";
        }

        return values.item(0).getTextContent().trim();
    }
}
