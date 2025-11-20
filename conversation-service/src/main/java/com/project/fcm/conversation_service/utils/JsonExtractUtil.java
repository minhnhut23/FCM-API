package com.project.fcm.conversation_service.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.UUID;
import java.util.List;

public class JsonExtractUtil {
    public static List<UUID> extractUserIds(String jsonUsers) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(jsonUsers, new TypeReference<List<UUID>>() {
            });
        } catch (Exception e) {
            throw new RuntimeException("Invalid jsonUsers format!", e);
        }
    }
}
