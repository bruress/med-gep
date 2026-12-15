package com.github.bruress.med_grep.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.bruress.med_grep.entity.ClosureReason;

public interface ClosureReasonRepository extends JpaRepository<ClosureReason, Integer> {
    Optional<ClosureReason> findByReason(String reason);
}
