package com.askPdf.backend.services;

import com.askPdf.backend.dto.ConversationResponse;
import com.askPdf.backend.entity.Conversation;
import com.askPdf.backend.entity.Document;
import com.askPdf.backend.entity.Message;
import com.askPdf.backend.entity.User;
import com.askPdf.backend.exception.ResourceNotFoundException;
import com.askPdf.backend.mapper.ConversationMapper;
import com.askPdf.backend.repository.ConversationRepository;
import com.askPdf.backend.repository.DocumentRepository;
import com.askPdf.backend.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class ConversationService {

    private final DocumentRepository documentRepository;
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final ConversationMapper conversationmapper;


    public ConversationResponse createConversation(User user , String documentId){

        if(documentRepository.findByIdAndUploadedBy(documentId,user).isEmpty()){
            throw new ResourceNotFoundException("Document not found or doesn't belong to you");
        }

        Document document = documentRepository.findByIdAndUploadedBy(documentId,user).orElseThrow(()-> new RuntimeException("No document exist"));


        Conversation conversation = Conversation.builder()
                .documentId(documentId)
                .user(user)
                .createdAt(LocalDateTime.now())
                .lastMessageAt(LocalDateTime.now())
                .build();

        Conversation savedConversation = conversationRepository.save(conversation);


        return conversationmapper.toResponse(savedConversation,document.getFileName(),0);

    }

    public List<ConversationResponse> getUserConversations(User user) {
        return conversationRepository.findByUser(user)
                .stream()
                .map(conversation -> conversationmapper.toResponse(
                        conversation,
                        documentRepository.findById(conversation.getDocumentId())
                                .orElseThrow(() -> new ResourceNotFoundException("Document not found"))
                                .getFileName(),
                        messageRepository.findByConversation(conversation).size()
                ))
                .collect(Collectors.toList());
    }

    public ConversationResponse getConversation(String conversationId,User user){

        Conversation conversation = conversationRepository.findByIdAndUser(conversationId,user)
                .orElseThrow(()-> new ResourceNotFoundException("Document not found or doesn't belong to you"));

       return conversationmapper.toResponse(conversation, documentRepository.findByIdAndUploadedBy(conversation.getDocumentId(),user).orElseThrow(()->new ResourceNotFoundException("No such document")).getFileName() ,messageRepository.findByConversation(conversation).size());
    }

    public void deleteConversation(String conversationId , User user){


        Conversation conversation = conversationRepository.findByIdAndUser(conversationId,user).orElseThrow(()->new RuntimeException("No conversation found"));
        conversationmapper.toResponse(conversation,
                documentRepository.findById(conversation.getDocumentId()).orElseThrow(()-> new ResourceNotFoundException("No such document uploaded")).getFileName(),
                messageRepository.findByConversation(conversation).size());


        messageRepository.deleteAll(messageRepository.findByConversation(conversation));
        conversationRepository.delete(conversation);

    }




}
