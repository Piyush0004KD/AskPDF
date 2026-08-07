package com.askPdf.backend.services;


import com.askPdf.backend.dto.MessageResponse;
import com.askPdf.backend.entity.Conversation;
import com.askPdf.backend.entity.Message;
import com.askPdf.backend.entity.User;
import com.askPdf.backend.entity.types.SenderType;
import com.askPdf.backend.mapper.MessageMapper;
import com.askPdf.backend.rag_services.RagService;
import com.askPdf.backend.repository.ConversationRepository;
import com.askPdf.backend.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final MessageMapper messageMapper;
    private final RagService ragService;

    public MessageResponse sendMessage(String conversationId, User user, String content){

        Conversation conversation=conversationRepository.findByIdAndUser(conversationId,user)
                .orElseThrow(()-> new RuntimeException("Create a Conversation first"));

        Message userMessage = Message.builder()
                .content(content)
                .conversation(conversation)
                .sentAt(LocalDateTime.now())
                .senderType(SenderType.USER)
                .build();
        messageRepository.save(userMessage);

        String answer = ragService.askRag(conversation.getDocumentId(),content,user.getEmail());
        Message aiMessage = Message.builder()
                .content(answer)
                .conversation(conversation)
                .sentAt(LocalDateTime.now())
                .senderType(SenderType.AI)
                .build();
        messageRepository.save(aiMessage);

        return messageMapper.toDto(userMessage);
    }

    public List<MessageResponse> getMessages(String conversationId,User user){

        Conversation conversation = conversationRepository.findByIdAndUser(conversationId,user)
                .orElseThrow(()->new RuntimeException("Create a Conversation first"));

        return messageRepository.findByConversation(conversation)
                .stream()
                .map(messageMapper::toDto)
                .collect(Collectors.toList());
    }

    public void deleteMessage(String messageId , User user){


        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found"));

        if (!message.getConversation().getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You can't delete this message");
        }
        messageRepository.delete(message);
    }

}
