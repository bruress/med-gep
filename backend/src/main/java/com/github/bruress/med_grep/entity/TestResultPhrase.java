package com.github.bruress.med_grep.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "test_result_phrases")
public class TestResultPhrase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "phrase_id")
    private Integer id;

    @Column(name = "phrase")
    private String phrase;

    // много фраз относится к одному результату
    // not null по миграции => fk связь обязательна
    @ManyToOne(optional = false)
    @JoinColumn(name = "test_result_id", nullable = false)
    private TestResult testResult;

    protected TestResultPhrase() {}

    public TestResultPhrase(String phrase, TestResult testResult) {
        this.phrase = phrase;
        this.testResult = testResult;
    }
}
