package com.github.bruress.med_grep.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.github.bruress.med_grep.entity.Template;

public interface TemplateRepository extends JpaRepository<Template, Integer> {
    Optional<Template> findByTemplateXmlId(String templateXmlId);

    @Query("select t.cct.code from Template t where t.templateXmlId = :templateXmlId")
    Optional<Integer> findCctCodeByTemplateXmlId(@Param("templateXmlId") String templateXmlId);
}
