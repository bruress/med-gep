package com.github.bruress.med_grep.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.bruress.med_grep.entity.ElasticsearchDocument;

public interface ElasticsearchDocumentRepository extends JpaRepository<ElasticsearchDocument, Integer> {
    Optional<ElasticsearchDocument> findByElasticJsonId(String elasticJsonId);
}
