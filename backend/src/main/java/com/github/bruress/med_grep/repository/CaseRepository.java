package com.github.bruress.med_grep.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.bruress.med_grep.entity.Case;
import com.github.bruress.med_grep.entity.Patient;

public interface CaseRepository extends JpaRepository<Case, Integer> {
    List<Case> findByPatient(Patient patient);
}
