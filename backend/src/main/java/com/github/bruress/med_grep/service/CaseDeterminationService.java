package com.github.bruress.med_grep.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.github.bruress.med_grep.entity.Cct;
import com.github.bruress.med_grep.entity.Hepatit;
import com.github.bruress.med_grep.repository.CctRepository;
import com.github.bruress.med_grep.repository.HepatitRepository;

@Service
public class CaseDeterminationService {

    @Autowired
    private HepatitRepository hepatitRepository;

    @Autowired
    private CctRepository cctRepository;

    public record TestData(
            String group,
            String result,
            LocalDate receivedDate
    ) {}

    public record CaseInput(
            String patientXmlId,
            String diagnosisCode,
            String documentCct,
            String templateName,
            String hospitalizationOutcome,
            Boolean isMainDiagnosis,
            Boolean isObservationDiagnosis,
            String institutionXmlCode,
            Boolean institutionIsOutpatient,
            LocalDate documentDate,
            Boolean isFirstCase,
            LocalDate lastCaseClosureDate,
            Boolean currentCaseConfirmed,
            List<TestData> tests
    ) {}

    public record DeterminationResult(
            String result,
            String hepatitStatus,
            String explanation,
            String message
    ) {}

    public DeterminationResult determine(CaseInput data) {
        if (data == null) {
            return error("Входные данные не переданы");
        }

        String cct = data.documentCct();
        if (cct == null) {
            return error("Поле documentCct не передано");
        }

        Integer cctCode = Integer.valueOf(cct);

        Cct documentType = cctRepository.findByCode(cctCode).orElse(null);

        if (documentType == null) {
            return error("CCT не найден в справочнике: " + cct);
        }

        String code = data.diagnosisCode();

        if (code == null) {
            return error("Поле diagnosisCode не передано");
        }

        code = code.trim().toUpperCase();

        Hepatit hepatit = hepatitRepository.findByCode(code).orElse(null);
        if (hepatit == null) {
            return error("Код МКБ не найден в справочнике: " + code);
        }

        String hepatitName = hepatit.getName();
        boolean acute = hepatitName.startsWith("Остр");
        boolean chronicB = hepatitName.startsWith("Хронический гепатит B");
        boolean chronicC = hepatitName.startsWith("Хронический гепатит C");

        if (!acute && !chronicB && !chronicC) {
            return error("Для кода МКБ пока нет правил определения случая: " + code);
        }

        if (Boolean.TRUE.equals(data.currentCaseConfirmed())) {
            return success("Подтвержден", "Случай уже подтвержден");
        }

        String templateName = data.templateName();
        boolean epicrisis = templateName != null && templateName.toLowerCase().contains("эпикриз");
        boolean examination = templateName != null && templateName.toLowerCase().contains("осмотр");

        boolean ikb = Boolean.TRUE.equals(data.institutionIsOutpatient());

        boolean hasDiagnosisKind = data.isMainDiagnosis() != null;
        boolean mainDiagnosis = Boolean.TRUE.equals(data.isMainDiagnosis());
        boolean first = data.isFirstCase();
        LocalDate closed = data.lastCaseClosureDate();

        if (acute) {
            if (epicrisis && hasDiagnosisKind && ikb && (first || data.documentDate().isAfter(closed.plusDays(30)))) { // с даты закрытия предыдущего случая по такому же типу гепатита не прошло более 30 календарных дней
                return success("Подтвержден", "Острый гепатит");
            }
            if (examination && mainDiagnosis && !first && !data.documentDate().isBefore(closed.plusDays(30))) {
                return success("Не подтвержден", "Острый гепатит");
            }
            return success("Основание не найдено", "Нет подходящего эпикриза или осмотра для острого гепатита");
        }

        if ("Медицинское свидетельство о смерти".equals(data.templateName())
                && "смерть".equalsIgnoreCase(data.hospitalizationOutcome()) && first) {
            return success("Подтвержден", "Первоначальная причина смерти указана в свидетельстве");
        }

        boolean validKdo = "Медицинское заключение КДО".equals(data.templateName()) && hasDiagnosisKind;

        boolean validObservation = ("Карта диспансерного наблюдения".equals(data.templateName()) || "Диспансерная карта формы 30/у".equals(data.templateName()))
                                    && Boolean.TRUE.equals(data.isObservationDiagnosis());

        boolean positiveTest = false;
        boolean latePcr = false;

        if (data.tests() != null) {
            // просматриваем анализы по одному
            for (int i=0; i < data.tests().size(); i++) {
                TestData test = data.tests().get(i);
                if (!"Положительный".equals(test.result())) {
                    continue;
                }

                // для хронического в нужен положительный скрининг
                if (chronicB && "Скрининг для ВГВ".equals(test.group())) {
                    positiveTest = true;
                }

                // для хронического с нужен положительный пцр
                if (chronicC && "ПЦР для ВГС".equals(test.group())) {
                    LocalDate testDate = test.receivedDate();

                    // для повторного случая считаем пцр только через три года после закрытия
                    boolean afterThreeYears = !first && closed != null && testDate != null
                            && !testDate.isBefore(closed.plusYears(3));

                    // для первичного случая срок не проверяем
                    if (first || afterThreeYears) {
                        positiveTest = true;
                    }
                    if (afterThreeYears) {
                        latePcr = true;
                    }
                }
            }
        }

        // проверяем, подходит ли документ с диагнозом для подтверждения случая
        if (examination && mainDiagnosis || epicrisis && hasDiagnosisKind && ikb || validKdo || validObservation) {
            // для подтверждения нужен положительный анализ
            if (positiveTest) {
                // повторный вгс + эпикриз из икб + основной/конкурирующий диагноз + положительный пцр после трех лет => подтвержден
                // повторный вгс + эпикриз из икб + положительный пцр после трех лет дают => не подтвержден
                if (chronicC && !first && epicrisis && hasDiagnosisKind && ikb && latePcr) {
                    return success("Нельзя определить", "В правилах совпали условия подтвержденного и неподтвержденного случая");
                }
                return success("Подтвержден", "Подходящий документ и положительный результат исследования");
            }
        }

        // для повторного вгс проверяем пцр после закрытия предыдущего случая
        if (chronicC && !first && latePcr) {
            // лабораторный документ должен быть из амбулаторной МО
            boolean allowedLab = "Результат лабораторного исследования".equals(templateName) && Boolean.TRUE.equals(data.institutionIsOutpatient());
            if (allowedLab || epicrisis && hasDiagnosisKind && ikb) {
                return success("Не подтвержден", "Повторный случай ВГС: положительный ПЦР после трех лет");
            }
        }
        return success("Основание не найдено", "Не найдены подходящий документ и положительный результат исследования");
    }

    private DeterminationResult success(String status, String explanation) {
        return new DeterminationResult("true", status, explanation, null);
    }

    private DeterminationResult error(String reason) {
        return new DeterminationResult("error", null, null, "Не удалось определить подтвержденность. " + reason);
    }

}
