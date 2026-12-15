package com.github.bruress.med_grep.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.bruress.med_grep.entity.Template;

public interface TemplateRepository extends JpaRepository<Template, Integer> {
    Optional<Template> findByTemplateXmlId(String templateXmlId);
}
