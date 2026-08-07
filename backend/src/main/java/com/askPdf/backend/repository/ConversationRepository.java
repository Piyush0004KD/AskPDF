package com.askPdf.backend.repository;

import com.askPdf.backend.entity.Conversation;
import com.askPdf.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConversationRepository extends JpaRepository<Conversation,String> {
    List<Conversation> findByUser(User user);
    Optional<Conversation> findByIdAndUser(String id, User user);
    List<Conversation> findByDocumentIdAndUser(String documentId,User user);

}
