package com.project.fcm.conversation_service.utils.mappers;

import com.project.fcm.conversation_service.dtos.responses.ConversationResponse;
import com.project.fcm.conversation_service.models.Conversation;
import com.project.fcm.conversation_service.models.ConversationUser;
import com.project.fcm.conversation_service.models.Message;

import java.util.Comparator;
import java.util.UUID;
import java.util.List;
import java.util.stream.Collectors;

public class ConversationMapper {
    public static ConversationResponse toConversationResponse(Conversation conversation, UUID currentUserId) {
        ConversationResponse res = new ConversationResponse();

        res.setId(conversation.getId());
        res.setImageUrl(conversation.getImageUrl());
        res.setName(conversation.getName());
        res.setType(conversation.getType());

        // User IDs
        List<UUID> userIds = conversation.getUsers().stream()
                .map(ConversationUser::getUserId)
                .collect(Collectors.toList());
        res.setUserIds(userIds);

        // Last message
        conversation.getMessages().stream()
                .max(Comparator.comparing(Message::getCreatedAt))
                .ifPresent(msg -> res.setLastMessage(MessageMapper.toMessageResponse(msg)));

        // Số tin nhắn chưa đọc
        long unread = conversation.getMessages().stream()
                .filter(msg -> conversation.getUsers().stream()
                        .filter(u -> u.getUserId().equals(currentUserId))
                        .anyMatch(u -> u.getReadTime() == null || msg.getCreatedAt().isAfter(u.getReadTime()))
                )
                .count();
        res.setUnreadCount(unread);

        return res;
    }
}
