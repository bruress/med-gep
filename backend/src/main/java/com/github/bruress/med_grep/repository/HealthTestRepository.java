package com.github.bruress.med_grep.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.bruress.med_grep.entity.Case;
import com.github.bruress.med_grep.entity.HealthTest;

public interface HealthTestRepository extends JpaRepository<HealthTest, Integer> {
    List<HealthTest> findByCaseRecord(Case caseRecord);
}
