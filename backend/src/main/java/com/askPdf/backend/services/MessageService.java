package com.askPdf.backend.services;


import com.askPdf.backend.dto.MessageResponse;
import com.askPdf.backend.entity.Conversation;
import com.askPdf.backend.entity.Message;
import com.askPdf.backend.entity.User;
import com.askPdf.backend.entity.types.SenderType;
import com.askPdf.backend.exception.BadRequestException;
import com.askPdf.backend.exception.ResourceNotFoundException;
import com.askPdf.backend.mapper.MessageMapper;
import com.askPdf.backend.rag_services.RagService;
import com.askPdf.backend.repository.ConversationRepository;
import com.askPdf.backend.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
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
                .orElseThrow(()-> new ResourceNotFoundException("Conversation not found"));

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
        conversation.setLastMessageAt(LocalDateTime.now());
        conversationRepository.save(conversation);

        return messageMapper.toDto(aiMessage);
    }

    public List<MessageResponse> getMessages(String conversationId,User user){

        Conversation conversation = conversationRepository.findByIdAndUser(conversationId,user)
                .orElseThrow(()->new ResourceNotFoundException("Conversation not found"));

        return messageRepository.findByConversation(conversation)
                .stream()
                .map(messageMapper::toDto)
                .collect(Collectors.toList());
    }

    public void deleteMessage(String messageId , User user){


        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found"));

        if (!message.getConversation().getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You can't delete this message");
        }
        messageRepository.delete(message);
    }

}
