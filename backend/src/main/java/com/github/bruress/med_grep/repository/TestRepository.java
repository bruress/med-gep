package com.github.bruress.med_grep.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.bruress.med_grep.entity.Test;

public interface TestRepository extends JpaRepository<Test, Integer> {
    Optional<Test> findByName(String name);
}
