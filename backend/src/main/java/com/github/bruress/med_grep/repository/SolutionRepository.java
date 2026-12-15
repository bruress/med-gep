package com.github.bruress.med_grep.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.bruress.med_grep.entity.Case;
import com.github.bruress.med_grep.entity.Solution;

public interface SolutionRepository extends JpaRepository<Solution, Integer> {
    List<Solution> findByCaseRecord(Case caseRecord);
}
