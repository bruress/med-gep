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
@Table(name = "solutions")
public class Solution {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "solution_id")
    private Integer id;

    // много решений относится к одному документу
    // not null по миграции => fk связь обязательна
    @ManyToOne(optional = false)
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    // много решений относится к одному случаю
    // not null по миграции => fk связь обязательна
    @ManyToOne(optional = false)
    @JoinColumn(name = "case_id", nullable = false)
    private Case caseRecord;

    @Column(name = "action")
    private String action;

    @Column(name = "explanation")
    private String explanation;

    protected Solution() {}

    public Solution(Document document, Case caseRecord, String action, String explanation) {
        this.document = document;
        this.caseRecord = caseRecord;
        this.action = action;
        this.explanation = explanation;
    }
}
