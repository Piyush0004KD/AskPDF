package com.askPdf.backend.dto;

import com.askPdf.backend.entity.types.SenderType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@Builder
@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class MessageResponse {
    private String id;
    private String content;
    private SenderType senderType;
    private LocalDateTime sentAt;

}
