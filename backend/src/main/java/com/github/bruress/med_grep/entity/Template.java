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
@Table(name = "templates")
public class Template {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "template_id")
    private Integer id;

    // много шаблонов относится к одному виду документа cct
    // not null по миграции => fk связь обязательна
    @ManyToOne(optional = false)
    @JoinColumn(name = "cct_id", nullable = false)
    private Cct cct;

    @Column(name = "template_xml_id")
    private String templateXmlId;

    @Column(name = "template_name")
    private String templateName;

    @Column(name = "template_version")
    private String templateVersion;

    protected Template() {}

    public Template(Cct cct, String templateXmlId, String templateName, String templateVersion) {
        this.cct = cct;
        this.templateXmlId = templateXmlId;
        this.templateName = templateName;
        this.templateVersion = templateVersion;
    }
}
