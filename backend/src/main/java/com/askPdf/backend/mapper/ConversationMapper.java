package com.askPdf.backend.mapper;

import com.askPdf.backend.dto.ConversationRequest;
import com.askPdf.backend.dto.ConversationResponse;
import com.askPdf.backend.entity.Conversation;
import com.askPdf.backend.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ConversationMapper {
    public Conversation toEntity(ConversationRequest request, User user) {

        return Conversation.builder()
                .user(user)
                .documentId(request.getDocumentId())
                .build();
    }

    public ConversationResponse toResponse(
            Conversation conversation,
            String documentName,
            int messageCount) {

        return ConversationResponse.builder()
                .id(conversation.getId())
                .documentName(documentName)
                .createdAt(conversation.getCreatedAt())
                .lastMessageAt(conversation.getLastMessageAt())
                .messageCount(messageCount)
                .build();
    }
}
