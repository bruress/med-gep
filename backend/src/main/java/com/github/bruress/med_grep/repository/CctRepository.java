package com.github.bruress.med_grep.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.bruress.med_grep.entity.Cct;

public interface CctRepository extends JpaRepository<Cct, Integer> {
    Optional<Cct> findByCode(Integer code);
}
