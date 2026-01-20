package com.project.fcm.conversation_service.utils.mappers;

import com.project.fcm.conversation_service.dtos.responses.MessageResponse;
import com.project.fcm.conversation_service.models.Message;
import com.project.fcm.conversation_service.models.MessageFile;

import java.util.List;
import java.util.stream.Collectors;

public class MessageMapper {
    public static MessageResponse toMessageResponse(Message message) {
        MessageResponse res = new MessageResponse();
        res.setConversationId(message.getConversation().getId());
        res.setId(message.getId());
        res.setSenderId(message.getSenderId());
        res.setMessage(message.getContent());
        res.setCreatedAt(message.getCreatedAt());

        List<String> files = message.getFiles().stream()
                .map(MessageFile::getFileUrl)
                .collect(Collectors.toList());
        res.setFiles(files);

        return res;
    }
}
