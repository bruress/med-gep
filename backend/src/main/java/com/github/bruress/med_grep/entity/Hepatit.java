package com.github.bruress.med_grep.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "hepatits")
public class Hepatit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "hepatit_id")
    private Integer id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "code")
    private String code;

    protected Hepatit() {}

    public Hepatit(String name, String code) {
        this.name = name;
        this.code = code;
    }

    public String getName() {
        return name;
    }
}
