package com.askPdf.backend.mapper;


import com.askPdf.backend.dto.MessageRequest;
import com.askPdf.backend.dto.MessageResponse;
import com.askPdf.backend.entity.Conversation;
import com.askPdf.backend.entity.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MessageMapper {

    public Message toEntity(MessageRequest request, Conversation conversation) {

        return Message.builder()
                .content(request.getContent())
                .conversation(conversation)
                .build();

    }

    public MessageResponse toDto(Message message){


        return MessageResponse.builder()
                .content(message.getContent())
                .id(message.getId())
                .senderType(message.getSenderType())
                .sentAt(message.getSentAt())
                .build();
    }


}
