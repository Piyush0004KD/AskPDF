package com.askPdf.backend.controller;

import com.askPdf.backend.dto.ConversationRequest;
import com.askPdf.backend.dto.ConversationResponse;
import com.askPdf.backend.entity.Conversation;
import com.askPdf.backend.entity.User;
import com.askPdf.backend.repository.ConversationRepository;
import com.askPdf.backend.repository.DocumentRepository;
import com.askPdf.backend.repository.UserRepository;
import com.askPdf.backend.services.ConversationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/conversation")
public class ConversationController {

    private final ConversationService conversationService;
    private final UserRepository userRepository;

    public User getCurrentUser(){
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        return userRepository.findByEmail(email).orElseThrow(()-> new RuntimeException("No such user Exist"));
    }

    @PostMapping
    public ResponseEntity<ConversationResponse> newConversation(@RequestBody ConversationRequest request){
        User user = getCurrentUser();
        ConversationResponse response = conversationService.createConversation(user , request.getDocumentId());
        return ResponseEntity.ok(response);
    }


    @GetMapping
    public ResponseEntity<List<ConversationResponse>> getAllConversation(){
        User user = getCurrentUser();
        return ResponseEntity.ok(conversationService.getUserConversations(user));
    }

    @GetMapping("/{conversationId}")
    public ResponseEntity<ConversationResponse> getParticularConversation(@PathVariable String conversationId){
        User user = getCurrentUser();
        ConversationResponse response = conversationService.getConversation(conversationId,user);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{conversationId}")
    public ResponseEntity<?> deleteConversation(@PathVariable String conversationId){
        User user = getCurrentUser();
        conversationService.deleteConversation(conversationId,user);
        return ResponseEntity.ok("Conversation Removed");
    }
}



