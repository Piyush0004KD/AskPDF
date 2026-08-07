package com.askPdf.backend.dto;

import com.askPdf.backend.entity.Conversation;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class MessageRequest {
    private String content;

}
