package com.project.fcm.event_service.services;

import org.springframework.web.multipart.MultipartFile;

public interface CloudinaryService {

    String uploadImage(MultipartFile file);

    void deleteImage(String publicId);

    String uploadDocument(MultipartFile file);

    void deleteDocument(String publicId);
}
