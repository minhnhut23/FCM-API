package com.project.fcm.conversation_service.services.impls;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.project.fcm.conversation_service.services.CloudinaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudinaryServiceImpl implements CloudinaryService {

    private final Cloudinary cloudinary;

    public String uploadImage(MultipartFile file) {
        System.out.println("⏳ Entering uploadFile() - file: " + file.getOriginalFilename());
        try {
            Map uploadResult = cloudinary.uploader().upload(file.getBytes(),
                    ObjectUtils.asMap("folder", "messages"));
            System.out.println("✅ Uploaded to Cloudinary: " + uploadResult.get("secure_url"));
            return uploadResult.get("secure_url").toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload image: " + e.getMessage());
        }
    }

    @Override
    public void deleteImage(String publicId) {
        try {
            cloudinary.uploader().destroy("messages/" + publicId, ObjectUtils.emptyMap());
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete image: " + e.getMessage());
        }
    }

    @Override
    public String extractPublicIdFromUrl(String imageUrl) {
        try {
            // https://res.cloudinary.com/ddpjrgmfw/image/upload/v1730393123/clubs/abc123.jpg
            String[] parts = imageUrl.split("/");
            String fileName = parts[parts.length - 1]; // abc123.jpg
            return fileName.substring(0, fileName.lastIndexOf('.')); // abc123
        } catch (Exception e) {
            return null;
        }
    }
}
