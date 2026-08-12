package com.askPdf.backend.dto;

import com.askPdf.backend.entity.Conversation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class MessageRequest {

    @NotBlank(message = "Message cannot be empty")
    @Size(max = 5000, message = "Message is too long")
    private String content;

}
