package com.askPdf.backend.repository;

import com.askPdf.backend.entity.Document;
import com.askPdf.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DocumentRepository extends JpaRepository<Document,String> {

    List<Document> findByUploadedBy(User uploadedBy);
    Optional<Document> findByIdAndUploadedBy(String documentId, User user);
}
