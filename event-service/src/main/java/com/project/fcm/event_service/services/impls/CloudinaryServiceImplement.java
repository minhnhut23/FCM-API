package com.project.fcm.event_service.services.impls;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.project.fcm.event_service.services.CloudinaryService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudinaryServiceImplement implements CloudinaryService {

    private final Cloudinary cloudinary;

    // Upload hình ảnh vào folder "clubs/images"
    public String uploadImage(MultipartFile file) {
        try {
            Map uploadResult = cloudinary.uploader().upload(file.getBytes(),
                    ObjectUtils.asMap("folder", "event/images"));
            return uploadResult.get("secure_url").toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload image: " + e.getMessage());
        }
    }

    // Upload file tài liệu vào folder "clubs/docs"
    public String uploadDocument(MultipartFile file) {
        try {
            Map<String, Object> options = Map.of(
                    "folder", "event/docs",
                    "resource_type", "auto" // auto = image, pdf, doc, docx,...
            );
            Map uploadResult = cloudinary.uploader().upload(file.getBytes(), options);
            return uploadResult.get("secure_url").toString();
        } catch (IOException e) {
            throw new RuntimeException("Upload document failed: " + file.getOriginalFilename(), e);
        }
    }

    @Override
    public void deleteImage(String publicId) {
        try {
            cloudinary.uploader().destroy("event/images/" + publicId, ObjectUtils.emptyMap());
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete image: " + e.getMessage());
        }
    }

    public void deleteDocument(String publicId) {
        try {
            cloudinary.uploader().destroy("event/docs/" + publicId, ObjectUtils.emptyMap());
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete document: " + e.getMessage());
        }
    }

}
