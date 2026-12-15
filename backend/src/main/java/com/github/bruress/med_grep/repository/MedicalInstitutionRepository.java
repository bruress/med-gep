package com.github.bruress.med_grep.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.bruress.med_grep.entity.MedicalInstitution;

public interface MedicalInstitutionRepository extends JpaRepository<MedicalInstitution, Integer> {
    Optional<MedicalInstitution> findByInstitutionXmlCode(String institutionXmlCode);
}
