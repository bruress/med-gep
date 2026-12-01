package com.github.bruress.med_grep.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchConfiguration;
import org.springframework.data.elasticsearch.client.ClientConfiguration;

@Configuration
// наследуем стандартную конфигурацию ElasticSearch
public class RegistrConfiguration extends ElasticsearchConfiguration {

    @Value("${spring.elasticsearch.url}")
    private String url;

    @Value("${spring.elasticsearch.ca-fingerprint}")
    private String caFingerprint;

    @Value("${spring.elasticsearch.username}")
    private String username;

    @Value("${spring.elasticsearch.password}")
    private String password;

    @Override
    // переопределяем метод, передавая настройки подключения к ластику
    public ClientConfiguration clientConfiguration() {
        return ClientConfiguration.builder()
        .connectedTo(url)
        .usingSsl(caFingerprint)
        .withBasicAuth(username, password)
        .build();
    }
}
