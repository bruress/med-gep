package com.github.bruress.med_grep.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "patients")
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "patient_id")
    private Integer id;

    @Column(name = "patient_xml_id", nullable = false)
    private String patientXmlId;

    @Column(name = "patient_name")
    private String patientName;

    @Column(name = "snils")
    private String snils;

    @Column(name = "oms")
    private String oms;

    protected Patient() {}

    public Patient(String patientXmlId, String patientName, String snils, String oms) {
        this.patientXmlId = patientXmlId;
        this.patientName = patientName;
        this.snils = snils;
        this.oms = oms;
    }
}
