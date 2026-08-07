package com.askPdf.backend.repository;

import com.askPdf.backend.entity.Conversation;
import com.askPdf.backend.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message,String> {
    List<Message> findByConversation(Conversation conversation);
    Optional<Message> findByIdAndConversation(String id, Conversation conversation);
}
