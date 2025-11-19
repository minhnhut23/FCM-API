package com.project.fcm.conversation_service.repositories;

import com.project.fcm.conversation_service.models.MessageFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MessageFileRepository extends JpaRepository<MessageFile, UUID> {
}
