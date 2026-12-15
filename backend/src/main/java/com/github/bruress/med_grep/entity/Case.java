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
@Table(name = "cases")
public class Case {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "case_id")
    private Integer id;

    // много случаем относиться к одному пациенту
    // not null по миграции => fk связь обязательна
    @ManyToOne(optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    // много случаев относится к одному типу гепатита
    // not null по миграции => fk связь обязательна
    @ManyToOne(optional = false)
    @JoinColumn(name = "hepatit_id", nullable = false)
    private Hepatit hepatit;

    @Column(name = "is_primary", nullable = false)
    private Boolean isPrimary;


    // много случаев может иметь одну причину закрытия
    // reason_id допускает null => fk связь необязательна
    @ManyToOne
    @JoinColumn(name = "reason_id")
    private ClosureReason reason;

    @Column(name = "is_open", nullable = false)
    private Boolean isOpen;

    @Column(name = "is_confirmed", nullable = false)
    private Boolean isConfirmed;

    @Column(name = "first_visit_date", nullable = false)
    private LocalDateTime firstVisitDate;

    @Column(name = "detection_date")
    private LocalDateTime detectionDate;

    @Column(name = "closure_date")
    private LocalDateTime closureDate;

    protected Case() {}

    public Case(Patient patient, Hepatit hepatit, Boolean isPrimary, ClosureReason reason,
                Boolean isOpen, Boolean isConfirmed, LocalDateTime firstVisitDate,
                LocalDateTime detectionDate, LocalDateTime closureDate) {
        this.patient = patient;
        this.hepatit = hepatit;
        this.isPrimary = isPrimary;
        this.reason = reason;
        this.isOpen = isOpen;
        this.isConfirmed = isConfirmed;
        this.firstVisitDate = firstVisitDate;
        this.detectionDate = detectionDate;
        this.closureDate = closureDate;
    }
}
