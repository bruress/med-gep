package com.github.bruress.med_grep.controller;

import java.io.IOException;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;



@RestController
@RequestMapping("/api/documents")

public class DocumentUploadController {

    @Value("${spring.storage.path}")
    private String storagePath;

    private static final Logger log =
        LoggerFactory.getLogger(DocumentUploadController.class); // получаем объект нашего класса

    @PostMapping("/upload")
    public ResponseEntity<String> upload(
        @RequestParam("file") MultipartFile file
    ) throws IOException {
        String fileName = file.getOriginalFilename();
        Path destination = Path.of(storagePath, fileName);
        file.transferTo(destination);
        log.info("Загружен файл: {}", fileName);
        return ResponseEntity.ok("Файл получен\n");
    }
}
