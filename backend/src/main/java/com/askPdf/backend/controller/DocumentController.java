package com.askPdf.backend.controller;

import com.askPdf.backend.entity.Document;
import com.askPdf.backend.entity.User;
import com.askPdf.backend.repository.UserRepository;
import com.askPdf.backend.services.DocumentService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;
    private final UserRepository userRepository;

    public User getCurrentUser(){
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        return userRepository.findByEmail(email).orElseThrow(()-> new RuntimeException("No such user Exist"));
    }

    @PostMapping("/uploadDocument")
    public ResponseEntity<Document> saveDocument(@RequestParam("file") MultipartFile file){

        if(file.isEmpty())
            throw new RuntimeException("File cannot be empty");

        User user = getCurrentUser();
        return ResponseEntity.ok(documentService.saveDocument(user,file));
    }

    @GetMapping
    public ResponseEntity<List<Document>> getDocument(){
        User user = getCurrentUser();

        return ResponseEntity.ok(documentService.getDocuments(user));
    }

    @GetMapping("/{documentId}")
    public ResponseEntity<Document> getDocument(@PathVariable String documentId){
        User user = getCurrentUser();
       Document document= documentService.getDocument(documentId,user);
        return ResponseEntity.ok(document);
    }

    @DeleteMapping("/{documentId}")
    public ResponseEntity<?> deleteDocument(@PathVariable @NotBlank String documentId){
        User user = getCurrentUser();
        documentService.deleteDocument(documentId,user);
        return ResponseEntity.ok("Document deleted");

    }


}
