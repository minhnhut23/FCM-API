package com.project.fcm.club_service.services.impls;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.project.fcm.club_service.services.CloudinaryService;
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
                    ObjectUtils.asMap("folder", "clubs/images"));
            return uploadResult.get("secure_url").toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload image: " + e.getMessage());
        }
    }

    public String uploadDocument(MultipartFile file) {
        try {
            Map<String, Object> options = ObjectUtils.asMap(
                    "folder", "clubs/docs",
                    "resource_type", "raw");

            Map uploadResult = cloudinary.uploader().upload(
                    file.getInputStream(),
                    options);

            return uploadResult.get("secure_url").toString();

        } catch (IOException e) {
            throw new RuntimeException("Upload document failed: " + file.getOriginalFilename(), e);
        }
    }

    @Override
    public void deleteImage(String publicId) {
        try {
            cloudinary.uploader().destroy("clubs/images/" + publicId, ObjectUtils.emptyMap());
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete image: " + e.getMessage());
        }
    }

    public void deleteDocument(String publicId) {
        try {
            cloudinary.uploader().destroy("clubs/docs/" + publicId, ObjectUtils.emptyMap());
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete document: " + e.getMessage());
        }
    }

}
