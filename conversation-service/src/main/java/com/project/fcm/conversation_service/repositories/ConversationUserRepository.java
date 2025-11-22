package com.project.fcm.conversation_service.repositories;

import com.project.fcm.conversation_service.models.Conversation;
import com.project.fcm.conversation_service.models.ConversationUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

public interface ConversationUserRepository extends JpaRepository<ConversationUser, UUID> {
    List<ConversationUser> findByUserIdOrderByConversation_CreatedAtDesc(UUID userId);

    Optional<ConversationUser> findByUserIdAndConversation(UUID userId, Conversation conversation);

    List<ConversationUser> findAllByConversation(Conversation conversation);
}
