package com.project.fcm.conversation_service.repositories;

import com.project.fcm.conversation_service.models.Conversation;
import com.project.fcm.conversation_service.models.ConversationUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

public interface ConversationUserRepository extends JpaRepository<ConversationUser, UUID> {

    @Query("SELECT cu.conversation FROM ConversationUser cu " +
            "JOIN cu.conversation c " +
            "LEFT JOIN Message m ON m.conversation.id = c.id " +
            "WHERE cu.userId = :userId " +
            "GROUP BY c.id, cu.id, c.name, c.imageUrl, c.type, c.createdAt, c.updatedAt " +
            "ORDER BY MAX(m.createdAt) DESC, c.createdAt DESC")
    List<Conversation> findConversationsSortedByLatestMessage(@Param("userId") UUID userId);

    @Query("SELECT cu.conversation FROM ConversationUser cu " +
            "JOIN cu.conversation c " +
            "LEFT JOIN Message m ON m.conversation.id = c.id " +
            "WHERE cu.userId = :userId AND LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "GROUP BY c.id, cu.id, c.name, c.imageUrl, c.type, c.createdAt, c.updatedAt " +
            "ORDER BY MAX(m.createdAt) DESC, c.createdAt DESC")
    List<Conversation> searchConversationsSortedByLatestMessage(@Param("keyword") String keyword, @Param("userId") UUID userId);

    Optional<ConversationUser> findByUserIdAndConversation(UUID userId, Conversation conversation);

    List<ConversationUser> findAllByConversation(Conversation conversation);
}
