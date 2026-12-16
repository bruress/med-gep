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
@Table(name = "documents")
public class Document {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "document_id")
    private Integer id;

    @Column(name = "document_xml_id")
    private String documentXmlId;

    // много документов относится к одному пациенту
    // not null по миграции => fk связь обязательна
    @ManyToOne(optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    // много документов использует один шаблон
    // not null по миграции => fk связь обязательна
    @ManyToOne(optional = false)
    @JoinColumn(name = "template_id", nullable = false)
    private Template template;

    // много документов может ссылаться на одну запись elasticsearch
    // not null по миграции => fk связь обязательна
    @ManyToOne(optional = false)
    @JoinColumn(name = "elastic_id", nullable = false)
    private ElasticsearchDocument elasticsearchDocument;

    // много документов относится к одной медорганизации
    // not null по миграции => fk связь обязательна
    @ManyToOne(optional = false)
    @JoinColumn(name = "institution_id", nullable = false)
    private MedicalInstitution institution;

    @Column(name = "creation_date", nullable = false)
    private LocalDateTime creationDate;

    @Column(name = "update_date", nullable = false)
    private LocalDateTime updateDate;

    @Column(name = "visit_date", nullable = false)
    private LocalDateTime visitDate;

    @Column(name = "uid_version")
    private String uidVersion;

    @Column(name = "is_recovered")
    private Boolean isRecovered;

    @Column(name = "is_main_diagnosis")
    private Boolean isMainDiagnosis;

    protected Document() {}

    public Document(String documentXmlId, Patient patient, Template template,
                    ElasticsearchDocument elasticsearchDocument, MedicalInstitution institution,
                    LocalDateTime creationDate, LocalDateTime visitDate, String uidVersion,
                    Boolean isRecovered, Boolean isMainDiagnosis) {
        this.documentXmlId = documentXmlId;
        this.patient = patient;
        this.template = template;
        this.elasticsearchDocument = elasticsearchDocument;
        this.institution = institution;
        this.creationDate = creationDate;
        this.updateDate = LocalDateTime.now();
        this.visitDate = visitDate;
        this.uidVersion = uidVersion;
        this.isRecovered = isRecovered;
        this.isMainDiagnosis = isMainDiagnosis;
    }
}
