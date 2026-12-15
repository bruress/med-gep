package com.github.bruress.med_grep.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.bruress.med_grep.entity.TestResultPhrase;

public interface TestResultPhraseRepository extends JpaRepository<TestResultPhrase, Integer> {
    Optional<TestResultPhrase> findByPhrase(String phrase);
}
