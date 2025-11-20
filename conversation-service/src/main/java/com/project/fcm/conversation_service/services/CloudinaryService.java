package com.project.fcm.conversation_service.services;

import org.springframework.web.multipart.MultipartFile;

public interface CloudinaryService {
    String uploadImage(MultipartFile file);

    void deleteImage(String publicId);

    String extractPublicIdFromUrl(String imageUrl);
}
