package com.github.bruress.med_grep.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.bruress.med_grep.entity.Document;
import com.github.bruress.med_grep.entity.Patient;

public interface DocumentRepository extends JpaRepository<Document, Integer> {
    Optional<Document> findByDocumentXmlId(String documentXmlId);
    List<Document> findByPatient(Patient patient);
}
