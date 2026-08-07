package com.askPdf.backend.services;

import com.askPdf.backend.entity.Conversation;
import com.askPdf.backend.entity.Document;
import com.askPdf.backend.entity.User;
import com.askPdf.backend.entity.types.DocumentStatus;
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

@RequiredArgsConstructor
@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final RagService ragService;


    public Document saveDocument(User user, MultipartFile file){



        String filename = file.getOriginalFilename();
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

            ragService.ingestDocument(file, saved.getId(), user.getEmail());

        return saved;
    }

    public Document getDocument(String documentId,User user){
        return documentRepository.findByIdAndUploadedBy(documentId,user).orElseThrow(()-> new RuntimeException("Document doesn't exist"));
    }

    public List<Document> getDocuments(User user){
        return documentRepository.findByUploadedBy(user);
    }


    public void deleteDocument(String documentId, User user) {
            Document document = documentRepository.findByIdAndUploadedBy(documentId, user)
                    .orElseThrow(() -> new RuntimeException("Document not found"));

            List<Conversation> conversations = conversationRepository.findByDocumentIdAndUser(documentId,user);

            for(Conversation conv : conversations) {
                messageRepository.deleteAll(messageRepository.findByConversation(conv));
            }
            conversationRepository.deleteAll(conversations);
            ragService.deleteDocument(documentId,user.getEmail());
            documentRepository.delete(document);

    }




}
