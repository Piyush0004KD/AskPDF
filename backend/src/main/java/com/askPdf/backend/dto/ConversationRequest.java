package com.askPdf.backend.dto;


import com.askPdf.backend.entity.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConversationRequest {

    @NotBlank(message = "document id should not be empty")
    private String documentId;
}
