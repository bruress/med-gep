package com.github.bruress.med_grep.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "elasticsearch_documents")
public class ElasticsearchDocument {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "elastic_id")
    private Integer id;

    @Column(name = "elastic_json_id", nullable = false)
    private String elasticJsonId;

    protected ElasticsearchDocument() {}

    public ElasticsearchDocument(String elasticJsonId) {
        this.elasticJsonId = elasticJsonId;
    }
}
