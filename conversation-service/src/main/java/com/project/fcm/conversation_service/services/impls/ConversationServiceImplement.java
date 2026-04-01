package com.project.fcm.conversation_service.services.impls;

import com.project.fcm.conversation_service.dtos.requests.*;
import com.project.fcm.conversation_service.dtos.responses.ConversationResponse;
import com.project.fcm.conversation_service.messaging.AddUserMessage;
import com.project.fcm.conversation_service.messaging.CreateConversationMessage;
import com.project.fcm.conversation_service.messaging.DeleteUserMessage;
import com.project.fcm.conversation_service.models.Conversation;
import com.project.fcm.conversation_service.models.ConversationUser;
import com.project.fcm.conversation_service.models.enums.ConversationType;
import com.project.fcm.conversation_service.repositories.ConversationRepository;
import com.project.fcm.conversation_service.repositories.ConversationUserRepository;
import com.project.fcm.conversation_service.services.CloudinaryService;
import com.project.fcm.conversation_service.services.ConversationService;
import com.project.fcm.conversation_service.utils.JsonExtractUtil;
import com.project.fcm.conversation_service.utils.mappers.ConversationMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConversationServiceImplement implements ConversationService {
    private final ConversationRepository conversationRepository;
    private final ConversationUserRepository userRepository;
    private final CloudinaryService cloudinaryService;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public List<ConversationResponse> getConversationListByUserId(UUID userId) {

        List<Conversation> conversationUsers =
                userRepository.findConversationsSortedByLatestMessage(userId);

        return conversationUsers.stream()
                .map(conversation -> ConversationMapper.toConversationResponse(conversation, userId))
                .collect(Collectors.toList());

    }

    @Override
    public ConversationResponse getById(UUID id, UUID userId) {

        Conversation cv = conversationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conversation not found!"));

        ConversationUser user = userRepository.findByUserIdAndConversation(userId, cv)
                .orElseThrow(() -> new RuntimeException("You are not in this Conversation!"));

        return ConversationMapper.toConversationResponse(cv, user.getUserId());
    }

    @Override
    @Transactional
    public ConversationResponse createConversationByAdmin(CreateConversationRequest request, UUID userId) {

        if (request.getJsonUsers().isEmpty()) {
            throw new RuntimeException("No user to add!");
        }

        Conversation cv = new Conversation();

        cv.setName(request.getConversationName());
        cv.setType(ConversationType.ManagerGroup);

        if (request.getImage()!= null && !request.getImage().isEmpty()) {
            String imageUrl = cloudinaryService.uploadImage(request.getImage());
            cv.setImageUrl(imageUrl);
        }

        cv = conversationRepository.save(cv);

        List<UUID> userIds = JsonExtractUtil.extractUserIds(request.getJsonUsers());
        userIds.add(userId);
        for (UUID u : userIds) {
            ConversationUser cu = new ConversationUser();

            cu.setConversation(cv);
            cu.setUserId(u);

            userRepository.save(cu);
        }

        return ConversationMapper.toConversationResponse(cv, userId);
    }

    @Override
    @Transactional
    public void addUserToConversation(AddUserRequest request, UUID userId) {
        Conversation cv = conversationRepository.findById(request.getConversationId())
                .orElseThrow(() -> new RuntimeException("Conversation not found!"));

        ConversationUser user = userRepository.findByUserIdAndConversation(userId, cv)
                .orElseThrow(() -> new RuntimeException("You are not in this Conversation!"));

        if (request.getUsers().isEmpty()) {
            throw new RuntimeException("No user to add!");
        }

        for (UUID u : request.getUsers()) {
            ConversationUser cu = new ConversationUser();

            cu.setConversation(cv);
            cu.setUserId(u);

            userRepository.save(cu);
        }

    }

    @Override
    @Transactional
    public void createClubConversation(CreateConversationMessage request) {
        Conversation cv = new Conversation();

        cv.setName(request.getConversationName());
        cv.setImageUrl(request.getImageUrl());
        cv.setType(ConversationType.Club);

        cv = conversationRepository.save(cv);

        for (UUID u : request.getUsers()) {
            ConversationUser cu = new ConversationUser();

            cu.setConversation(cv);
            cu.setUserId(u);

            userRepository.save(cu);
            ConversationResponse res = ConversationMapper.toConversationResponse(cv, u);
            messagingTemplate.convertAndSendToUser(
                    u.toString(),
                    "/queue/messages", // Hoặc một queue riêng như /queue/conversations
                    res
            );
        }

    }

    @Override
    @Transactional
    public void updateCLubConversation(UpdateClubConversationRequest request) {
        Conversation cv = conversationRepository.findByName(request.getClubOldName())
                .orElseThrow(() -> new RuntimeException("Conversation not found!"));

        cv.setImageUrl(request.getImageUrl());
        cv.setName(request.getConversationName());

        conversationRepository.save(cv);

        // REALTIME: Lấy tất cả user trong group này
        List<ConversationUser> members = userRepository.findAllByConversation(cv);

        for (ConversationUser member : members) {
            // Gửi thông tin hội thoại đã cập nhật
            ConversationResponse response = ConversationMapper.toConversationResponse(cv, member.getUserId());
            // Thêm flag để FE biết đây là lệnh UPDATE
            response.setUpdateAction("UPDATE_INFO");

            messagingTemplate.convertAndSendToUser(
                    member.getUserId().toString(),
                    "/queue/messages",
                    response
            );
        }
    }

    @Override
    @Transactional
    public void addUser(AddUserMessage request) {
        Conversation cv = conversationRepository.findByName(request.getClubName())
                .orElseThrow(() -> new RuntimeException("Conversation not found!"));

        if (request.getUserId() == null) {
            throw new RuntimeException("No user to add!");
        }

        ConversationUser cu = new ConversationUser();

        cu.setConversation(cv);
        cu.setUserId(request.getUserId());

        userRepository.save(cu);
        ConversationResponse responseForNewUser = ConversationMapper.toConversationResponse(cv, request.getUserId());
        responseForNewUser.setUpdateAction("NEW_CONVERSATION");

        messagingTemplate.convertAndSendToUser(
                request.getUserId().toString(),
                "/queue/messages",
                responseForNewUser
        );
    }

    @Override
    public void deleteUserFromConversation(DeleteUserMessage request) {
        Conversation cv = conversationRepository.findByName(request.getClubName())
                .orElseThrow(() -> new RuntimeException("Conversation not found!"));

        if (request.getUserId() == null) {
            throw new RuntimeException("No user to delete!");
        }

        ConversationUser user = userRepository.findByUserIdAndConversation(request.getUserId(), cv)
                .orElseThrow(() -> new RuntimeException("This user are not in this Conversation!"));

        userRepository.delete(user);

        Map<String, Object> deletePayload = new HashMap<>();
        deletePayload.put("conversationId", cv.getId());
        deletePayload.put("updateAction", "REMOVE_CONVERSATION");

        messagingTemplate.convertAndSendToUser(
                request.getUserId().toString(),
                "/queue/messages",
                deletePayload
        );
    }

    @Override
    public void deleteUserConversation(DeleteUserRequest request, UUID userId) {
        Conversation cv = conversationRepository.findById(request.getConversationId())
                .orElseThrow(() -> new RuntimeException("Conversation not found!"));

        userRepository.findByUserIdAndConversation(userId, cv)
                .orElseThrow(() -> new RuntimeException("You are not in this Conversation!"));

        if (request.getUserId() == null) {
            throw new RuntimeException("No user to delete!");
        }

        ConversationUser user = userRepository.findByUserIdAndConversation(request.getUserId(), cv)
                .orElseThrow(() -> new RuntimeException("This user are not in this Conversation!"));

        userRepository.delete(user);
    }

    @Override
    public void deleteConversation(UUID conversationId, UUID userId) {
        Conversation cv = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found!"));

        userRepository.findByUserIdAndConversation(userId, cv)
                .orElseThrow(() -> new RuntimeException("You are not in this Conversation!"));

        conversationRepository.delete(cv);
    }

    @Override
    @Transactional
    public ConversationResponse updateConversation(UpdateConversationRequest request, UUID userId) {

        Conversation cv = conversationRepository.findById(request.getConversationId())
                .orElseThrow(() -> new RuntimeException("Conversation not found!"));

        userRepository.findByUserIdAndConversation(userId, cv)
                .orElseThrow(() -> new RuntimeException("You are not in this Conversation!"));

        cv.setName(request.getConversationName());

        if (request.getImage() != null && !request.getImage().isEmpty() && cv.getImageUrl() != null) {
            String oldPublicId = cloudinaryService.extractPublicIdFromUrl(cv.getImageUrl());
            if (oldPublicId != null){
                cloudinaryService.deleteImage(oldPublicId);
            }

            String newImageUrl = cloudinaryService.uploadImage(request.getImage());
            cv.setImageUrl(newImageUrl);
        }

        conversationRepository.save(cv);

        return ConversationMapper.toConversationResponse(cv, userId);
    }

    @Override
    public List<ConversationResponse> searchConversation(String keyword, UUID userId) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getConversationListByUserId(userId);
        }

        List<Conversation> conversations =
                userRepository.searchConversationsSortedByLatestMessage(keyword.trim(), userId);

        return conversations.stream()
                .map(conversation -> ConversationMapper.toConversationResponse(conversation, userId))
                .collect(Collectors.toList());
    }

    @Override
    public void markAsRead(UUID conversationId, UUID userId) {
        Conversation cv = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        ConversationUser userLink = userRepository.findByUserIdAndConversation(userId, cv)
                .orElseThrow(() -> new RuntimeException("User not in conversation"));

        userLink.setReadTime(LocalDateTime.now());
        userRepository.save(userLink);
    }
}
