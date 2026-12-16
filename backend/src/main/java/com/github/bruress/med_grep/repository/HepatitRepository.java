package com.github.bruress.med_grep.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.bruress.med_grep.entity.Hepatit;

public interface HepatitRepository extends JpaRepository<Hepatit, Integer> {
    Optional<Hepatit> findByCode(String code);
    Optional<Hepatit> findByName(String name);
}
