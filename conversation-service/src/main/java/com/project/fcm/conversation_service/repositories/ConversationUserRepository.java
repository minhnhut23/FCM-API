package com.project.fcm.conversation_service.repositories;

import com.project.fcm.conversation_service.models.ConversationUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ConversationUserRepository extends JpaRepository<ConversationUser, UUID> {
}
