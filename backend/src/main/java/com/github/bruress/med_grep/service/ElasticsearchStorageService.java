package com.github.bruress.med_grep.service;

import java.io.IOException;
import java.io.StringReader;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.IndexRequest;
import co.elastic.clients.json.JsonData;
import org.springframework.stereotype.Service;

@Service
public class ElasticsearchStorageService {

    private final ElasticsearchClient elasticsearchClient;

    public ElasticsearchStorageService(ElasticsearchClient elasticsearchClient) {
        this.elasticsearchClient = elasticsearchClient;
    }

    public String save(String json) throws IOException {
        IndexRequest<JsonData> request = IndexRequest.of(builder -> builder
                .index("medical-documents")
                .withJson(new StringReader(json)));

        return elasticsearchClient.index(request).id();
    }
}
