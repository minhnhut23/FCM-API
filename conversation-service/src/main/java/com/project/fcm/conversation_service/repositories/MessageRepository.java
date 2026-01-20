package com.project.fcm.conversation_service.repositories;

import com.project.fcm.conversation_service.models.Conversation;
import com.project.fcm.conversation_service.models.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {
    Page<Message> findByConversationOrderByCreatedAtDesc(Conversation conversation, Pageable pageable);

    boolean existsBySenderIdAndContentAndConversation(
            UUID senderId,
            String content,
            Conversation conversation
    );
}
