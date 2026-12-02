package com.github.bruress.med_grep.service;

import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.dataformat.xml.XmlMapper;

@Service
public class XmlToJsonService {

    private final XmlMapper xmlMapper = new XmlMapper();
    private final JsonMapper jsonMapper;

    public XmlToJsonService(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public String convert(byte[] xml) {
        return jsonMapper.writeValueAsString(xmlMapper.readTree(xml));
    }
}
