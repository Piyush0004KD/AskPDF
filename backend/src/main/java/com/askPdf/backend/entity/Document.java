package com.askPdf.backend.entity;


import com.askPdf.backend.entity.types.DocumentStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "documents")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    String fileName;
    String fileType;


    @ManyToOne
    @JoinColumn(name="user_id",nullable=false)
    private User uploadedBy;

    private Long fileSize;

    @Enumerated(EnumType.STRING)
    private DocumentStatus status;

    private LocalDateTime uploadedAt;




}
