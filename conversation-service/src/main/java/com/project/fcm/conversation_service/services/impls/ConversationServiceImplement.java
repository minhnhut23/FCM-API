package com.project.fcm.conversation_service.services.impls;

import com.project.fcm.conversation_service.dtos.request.AddUserRequest;
import com.project.fcm.conversation_service.dtos.request.CreateClubConversationRequest;
import com.project.fcm.conversation_service.dtos.request.CreateConversationRequest;
import com.project.fcm.conversation_service.dtos.request.UpdateConversationRequest;
import com.project.fcm.conversation_service.dtos.response.ConversationResponse;
import com.project.fcm.conversation_service.models.Conversation;
import com.project.fcm.conversation_service.models.ConversationUser;
import com.project.fcm.conversation_service.models.enums.ConversationType;
import com.project.fcm.conversation_service.repositories.ConversationRepository;
import com.project.fcm.conversation_service.repositories.ConversationUserRepository;
import com.project.fcm.conversation_service.services.ConversationService;
import com.project.fcm.conversation_service.utils.mappers.ConversationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConversationServiceImplement implements ConversationService {
    private final ConversationRepository conversationRepository;
    private final ConversationUserRepository userRepository;

    @Override
    public List<ConversationResponse> getConversationListByUserId(UUID userId) {

        List<ConversationUser> conversationUsers =
                userRepository.findByUserIdOrderByConversation_CreatedAtDesc(userId);

        return conversationUsers.stream()
                .map(ConversationUser::getConversation)
                .distinct()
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
    public ConversationResponse createConversation(CreateConversationRequest request, UUID userId) {

        Conversation cv = new Conversation();

        cv.setName(request.getConversationName());
        cv.setImageUrl(request.getImageUrl());
        cv.setType(ConversationType.ManagerGroup);

        cv = conversationRepository.save(cv);

        for (UUID u : request.getUsers()) {
            ConversationUser cu = new ConversationUser();

            cu.setConversation(cv);
            cu.setUserId(u);

            userRepository.save(cu);
        }

        return ConversationMapper.toConversationResponse(cv, userId);
    }

    @Override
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
    public void createClubConversation(CreateClubConversationRequest request) {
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
        }

    }

    @Override
    public void updateCLubConversation(UpdateConversationRequest request) {
        Conversation cv = conversationRepository.findByName(request.getClubOldName())
                .orElseThrow(() -> new RuntimeException("Conversation not found!"));

        cv.setImageUrl(request.getImageUrl());
        cv.setName(request.getConversationName());

        conversationRepository.save(cv);
    }
}
