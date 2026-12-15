package com.github.bruress.med_grep.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "health_tests")
public class HealthTest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "health_test")
    private Integer id;

    // много исследований относится к одному документу
    // not null по миграции => fk связь обязательна
    @ManyToOne(optional = false)
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    // много исследований может относиться к одному случаю
    // case_id допускает null => fk связь необязательна
    @ManyToOne
    @JoinColumn(name = "case_id")
    private Case caseRecord;

    // много исследований относится к одному виду теста
    // not null по миграции => fk связь обязательна
    @ManyToOne(optional = false)
    @JoinColumn(name = "test_id", nullable = false)
    private Test test;

    // много исследований может иметь один результат
    // not null по миграции => fk связь обязательна
    @ManyToOne(optional = false)
    @JoinColumn(name = "test_result_id", nullable = false)
    private TestResult testResult;

    // много исследований относится к одной медорганизации
    // not null по миграции => fk связь обязательна
    @ManyToOne(optional = false)
    @JoinColumn(name = "institution_id", nullable = false)
    private MedicalInstitution institution;

    @Column(name = "test_date", nullable = false)
    private LocalDateTime testDate;

    protected HealthTest() {}

    public HealthTest(Document document, Case caseRecord, Test test, TestResult testResult,
                      MedicalInstitution institution, LocalDateTime testDate) {
        this.document = document;
        this.caseRecord = caseRecord;
        this.test = test;
        this.testResult = testResult;
        this.institution = institution;
        this.testDate = testDate;
    }
}
