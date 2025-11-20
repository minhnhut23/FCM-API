package com.project.fcm.conversation_service.repositories;

import com.project.fcm.conversation_service.models.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ConversationRepository extends JpaRepository<Conversation, UUID> {
}
