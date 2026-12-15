package com.github.bruress.med_grep.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.bruress.med_grep.entity.TestResult;

public interface TestResultRepository extends JpaRepository<TestResult, Integer> {
    Optional<TestResult> findByResult(String result);
}
