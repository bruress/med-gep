package com.github.bruress.med_grep.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Service
public class ParseService {
    @Autowired
    private JsonMapper jsonMapper;

    public record ParsedData(
            String templateXmlId,
            String templateName,
            String templateVersion,
            String cctCode,
            String cctName,
            String documentXmlId,
            String patientXmlId,
            String patientName,
            String patientSnils,
            String patientOms,
            String uidVersion,
            String creationDate,
            String visitDate,
            String institutionName,
            String institutionXmlCode,
            Boolean institutionIsOutpatient,
            String hospitalizationOutcome,
            Boolean isRecovered,
            String hepatitisCode,
            String hepatitisName,
            Boolean isMainDiagnosis,
            Boolean isPrimary,
            Boolean isOpen,
            Boolean isConfirmed,
            String closureReason,
            String firstVisitDate,
            String detectionDate,
            String closureDate,
            String researchName,
            String researchDate,
            String researchResult,
            String testName,
            String testResult,
            String testDate,
            String solutionAction,
            String solutionExplanation
    ) {}

    public ParsedData parse(String json) {
        // ноды
        JsonNode root = jsonMapper.readTree(json);
        JsonNode cctNode = root.path("cct");
        JsonNode contextNode = root.path("context");
        JsonNode detailsNode = contextNode.path("Подробности_контекста");
        JsonNode patientNode = detailsNode.path("Пациент");
        JsonNode hospitalizationNode = detailsNode.path("Данные_о_пациенте_и_времени_его_пребывания_в_больнице");
        JsonNode institutionNode = detailsNode.path("Структура_медицинской_организации");
        JsonNode mainDiagnosisNode = detailsNode.path("Диагноз").path("Основной_диагноз");
        JsonNode competingDiagnosisNode = detailsNode.path("Диагноз").path("Конкурирующий_диагноз");
        JsonNode diagnosisNode = mainDiagnosisNode.isMissingNode() ? competingDiagnosisNode : mainDiagnosisNode;
        JsonNode caseNode = diagnosisNode.path("Данные_случая");
        JsonNode researchNode = detailsNode.path("Инструментальные_исследования").path("data").path("Исследование");
        JsonNode solutionNode = detailsNode.path("Решение_по_случаю");

        String templateXmlId = root.path("template_id").asText(null);
        String templateName = root.path("name").path("value").asText(null);
        String templateVersion = templateXmlId == null ? null : templateXmlId.substring(templateXmlId.lastIndexOf('.') + 1);    // чтобы не брать точку
        String cctCode = cctNode.path("code").asText(null);
        String cctName = cctNode.path("name").asText(null);

        String documentXmlId = detailsNode.path("ИД_документа").path("value").path("id").asText(null);
        String patientXmlId = patientNode.path("ИД_пациента").path("value").path("id").asText(null);
        String patientName = patientNode.path("ФИО_пациента").path("value").path("fio").asText(null);
        String patientSnils = patientNode.path("СНИЛС_пациента").path("value").path("snils").asText(null);
        String patientOms = patientNode.path("ОМС_пациента").path("value").path("oms").asText(null);
        String uidVersion = root.path("uid").path("value").asText(null);

        String creationDate = detailsNode.path("Дата_создания_документа").path("value").path("value").asText(null);
        String visitDate = hospitalizationNode.path("Прием").path("Дата_приема").path("value").asText(null);
        String hospitalizationOutcome = hospitalizationNode.path("Исход_госпитализации").path("value").asText(null);
        Boolean recovered = hospitalizationOutcome == null ? null : hospitalizationOutcome.equalsIgnoreCase("выздоровление");

        String institutionName = institutionNode.path("Наименование").path("value").path("value").asText(null);
        String institutionXmlCode = institutionNode.path("ИД_объекта").path("value").path("id").asText(null);
        JsonNode outpatientNode = institutionNode.path("Амбулаторная_медицинская_организация").path("value");
        Boolean outpatient = readBoolean(outpatientNode);

        String hepatitisCode = diagnosisNode.path("data").path("Код_по_МКБ_10").path("value").path("defining_code").path("code_string").asText(null);
        String hepatitisName = diagnosisNode.path("data").path("Развернутый_клинический_диагноз").path("value").path("value").asText(null);

        Boolean isMainDiagnosis = mainDiagnosisNode.isMissingNode() ? (competingDiagnosisNode.isMissingNode() ? null : false) : true;

        JsonNode primaryCaseNode = caseNode.path("Первичность").path("value");
        Boolean primaryCase = readBoolean(primaryCaseNode);

        JsonNode openCaseNode = caseNode.path("Случай_открыт").path("value");
        Boolean openCase = readBoolean(openCaseNode);
        JsonNode confirmedCaseNode = caseNode.path("Случай_подтвержден").path("value");
        Boolean confirmedCase = readBoolean(confirmedCaseNode);
        String closureReason = caseNode.path("Причина_закрытия").path("value").path("value").asText(null);
        String firstVisitDate = caseNode.path("Дата_первичного_обращения").path("value").path("value").asText(null);
        String detectionDate = caseNode.path("Дата_выявления").path("value").path("value").asText(null);
        String closureDate = caseNode.path("Дата_закрытия").path("value").path("value").asText(null);

        String researchName = researchNode.path("value").asText(null);
        String researchDate = researchNode.path("Дата_исследования").path("value").asText(null);
        String researchResult = researchNode.path("Описание_результатов").path("value").asText(null);
        String testName = researchNode.path("Наименование").path("value").asText(null);
        String testResult = researchNode.path("Результат").path("value").asText(null);
        String testDate = researchNode.path("Дата_исследования").path("value").asText(null);

        String solutionAction = solutionNode.path("Действие").path("value").asText(null);
        String solutionExplanation = solutionNode.path("Обоснование").path("value").asText(null);

        return new ParsedData(
                templateXmlId, templateName, templateVersion, cctCode, cctName,
                documentXmlId, patientXmlId, patientName, patientSnils, patientOms,
                uidVersion, creationDate, visitDate, institutionName, institutionXmlCode, outpatient,
                hospitalizationOutcome, recovered,
                hepatitisCode, hepatitisName, isMainDiagnosis,
                primaryCase, openCase, confirmedCase, closureReason,
                firstVisitDate, detectionDate, closureDate, researchName, researchDate, researchResult,
                testName, testResult, testDate, solutionAction, solutionExplanation
        );
    }

    private Boolean readBoolean(JsonNode node) {
        if (node.isBoolean()) {
            return node.booleanValue();
        }
        if ("true".equalsIgnoreCase(node.asText())) {
            return true;
        }
        if ("false".equalsIgnoreCase(node.asText())) {
            return false;
        }
        return null;
    }

}
