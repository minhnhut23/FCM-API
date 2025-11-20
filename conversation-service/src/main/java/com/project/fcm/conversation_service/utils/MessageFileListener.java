package com.project.fcm.conversation_service.utils;

import com.project.fcm.conversation_service.models.MessageFile;
import com.project.fcm.conversation_service.services.CloudinaryService;
import jakarta.persistence.PostRemove;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class MessageFileListener {

    @Autowired
    private CloudinaryService cloudinaryService;

    @PostRemove
    public void onDelete(MessageFile file) {
        if (file.getFileUrl() != null) {
            String publicId = cloudinaryService.extractPublicIdFromUrl(file.getFileUrl());
            cloudinaryService.deleteImage(publicId);
        }
    }
}
