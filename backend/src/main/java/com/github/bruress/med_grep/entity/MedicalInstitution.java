package com.github.bruress.med_grep.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "medical_institutions")
public class MedicalInstitution {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "institution_id")
    private Integer id;

    @Column(name = "name")
    private String name;

    @Column(name = "institution_xml_code")
    private String institutionXmlCode;

    @Column(name = "is_outpatient")
    private Boolean isOutpatient;

    protected MedicalInstitution() {}

    public MedicalInstitution(String name, String institutionXmlCode, Boolean isOutpatient) {
        this.name = name;
        this.institutionXmlCode = institutionXmlCode;
        this.isOutpatient = isOutpatient;
    }
}
