package com.askPdf.backend.controller;

import com.askPdf.backend.dto.MessageRequest;
import com.askPdf.backend.dto.MessageResponse;
import com.askPdf.backend.entity.User;
import com.askPdf.backend.repository.UserRepository;
import com.askPdf.backend.services.MessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/conversations/{conversationId}/messages")
public class MessageController {

    private final MessageService messageService;
    private final UserRepository userRepository;

    public User getCurrentUser(){
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        return userRepository.findByEmail(email).orElseThrow(()-> new RuntimeException("No such user Exist"));
    }

    @PostMapping
    public ResponseEntity<MessageResponse> sendMessage(@PathVariable String conversationId, @Valid @RequestBody MessageRequest request){
        User user = getCurrentUser();
        MessageResponse response=messageService.sendMessage(conversationId,user, request.getContent());

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<MessageResponse>> getAllMessage(@PathVariable String conversationId){
        User user = getCurrentUser();
        return ResponseEntity.ok(messageService.getMessages(conversationId,user));

    }

    @DeleteMapping("/{messageId}")
    public ResponseEntity<?> deleteMessage(@PathVariable String messageId){
        User user = getCurrentUser();
        messageService.deleteMessage(messageId,user);
        return ResponseEntity.ok("the user deleted");
    }

}
