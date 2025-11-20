package com.project.fcm.conversation_service.repositories;

import com.project.fcm.conversation_service.models.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {
}
