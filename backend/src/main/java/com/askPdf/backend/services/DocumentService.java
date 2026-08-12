package com.askPdf.backend.services;

import com.askPdf.backend.entity.Conversation;
import com.askPdf.backend.entity.Document;
import com.askPdf.backend.entity.User;
import com.askPdf.backend.entity.types.DocumentStatus;
import com.askPdf.backend.exception.BadRequestException;
import com.askPdf.backend.exception.RagServiceException;
import com.askPdf.backend.exception.ResourceNotFoundException;
import com.askPdf.backend.rag_services.RagService;
import com.askPdf.backend.repository.ConversationRepository;
import com.askPdf.backend.repository.DocumentRepository;
import com.askPdf.backend.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final RagService ragService;
    private static final Set<String> ALLOWED_TYPES = Set.of(
            "application/pdf",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "text/plain"
    );


    public Document saveDocument(User user, MultipartFile file){

        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File cannot be empty");
        }

        String filename = file.getOriginalFilename();

        if (file.getSize() > 10 * 1024 * 1024) {
            throw new BadRequestException("File size cannot exceed 10 MB");
        }
        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new BadRequestException(
                    "Only PDF, DOCX, and TXT files are supported"
            );
        }
        long fileSize = file.getSize();

        String fileType = file.getContentType();

        Document document=  Document.builder()
                            .fileName(filename)
                            .fileSize(fileSize)
                            .fileType(fileType)
                            .uploadedBy(user)
                            .status(DocumentStatus.PROCESSING)
                            .uploadedAt(LocalDateTime.now())
                            .build();

        Document saved = documentRepository.save(document);

        try {
            ragService.ingestDocument(file, saved.getId(), user.getEmail());
            saved.setStatus(DocumentStatus.READY);
        } catch (RagServiceException e) {
            saved.setStatus(DocumentStatus.ERROR);
            documentRepository.save(saved);
            throw e;
        }

        return documentRepository.save(saved);
    }

    public Document getDocument(String documentId,User user){
        return documentRepository.findByIdAndUploadedBy(documentId,user).orElseThrow(()-> new ResourceNotFoundException("Document doesn't exist"));
    }

    public List<Document> getDocuments(User user){
        return documentRepository.findByUploadedBy(user);
    }


    public void deleteDocument(String documentId, User user) {
            Document document = documentRepository.findByIdAndUploadedBy(documentId, user)
                    .orElseThrow(() -> new ResourceNotFoundException("Document not found"));

            List<Conversation> conversations = conversationRepository.findByDocumentIdAndUser(documentId,user);

            for(Conversation conv : conversations) {
                messageRepository.deleteAll(messageRepository.findByConversation(conv));
            }
            conversationRepository.deleteAll(conversations);
            ragService.deleteDocument(documentId,user.getEmail());
            documentRepository.delete(document);

    }




}
