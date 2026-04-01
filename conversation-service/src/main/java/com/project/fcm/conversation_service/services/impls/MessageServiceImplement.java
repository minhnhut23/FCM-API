package com.project.fcm.conversation_service.services.impls;

import com.project.fcm.conversation_service.dtos.requests.SendMessageRequest;
import com.project.fcm.conversation_service.dtos.responses.MessageResponse;
import com.project.fcm.conversation_service.models.Conversation;
import com.project.fcm.conversation_service.models.ConversationUser;
import com.project.fcm.conversation_service.models.Message;
import com.project.fcm.conversation_service.models.MessageFile;
import com.project.fcm.conversation_service.repositories.ConversationRepository;
import com.project.fcm.conversation_service.repositories.ConversationUserRepository;
import com.project.fcm.conversation_service.repositories.MessageFileRepository;
import com.project.fcm.conversation_service.repositories.MessageRepository;
import com.project.fcm.conversation_service.services.CloudinaryService;
import com.project.fcm.conversation_service.services.MessageService;
import com.project.fcm.conversation_service.utils.mappers.MessageMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MessageServiceImplement implements MessageService {

    private final ConversationRepository conversationRepository;
    private final ConversationUserRepository userRepository;
    private final MessageRepository messageRepository;
    private final CloudinaryService cloudinaryService;
    private final MessageFileRepository fileRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public Page<MessageResponse> getMessage(int page, int size, UUID conversationId, UUID userId) {

        Conversation cv = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found!"));

        ConversationUser user = userRepository.findByUserIdAndConversation(userId, cv)
                .orElseThrow(() -> new RuntimeException("You are not in this Conversation!"));

        Pageable pageable = PageRequest.of(page, size);

        Page<Message> messages = messageRepository.findByConversationOrderByCreatedAtDesc(cv, pageable);

        user.setReadTime(LocalDateTime.now());
        userRepository.save(user);

        return messages.map(MessageMapper::toMessageResponse);
    }

    @Override
    @Transactional
    public void sendMessage(SendMessageRequest request, UUID conversationId, UUID userId) {

        Conversation cv = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found!"));

        ConversationUser user = userRepository.findByUserIdAndConversation(userId, cv)
                .orElseThrow(() -> new RuntimeException("You are not in this Conversation!"));

        user.setReadTime(LocalDateTime.now());
        userRepository.save(user);

        if(request.getFiles() == null && (request.getMessage().isEmpty() || request.getMessage().trim().isBlank())) {
            throw new RuntimeException("Message can not be null!");
        }

        Message message = new Message();
        message.setSenderId(userId);
        message.setContent(request.getMessage());
        message.setConversation(cv);

        messageRepository.save(message);

        if (request.getFiles() != null && !request.getFiles().isEmpty()) {
            List<MessageFile> imageEntities = new ArrayList<>();

            for (MultipartFile file : request.getFiles()) {
                String fileUrl = cloudinaryService.uploadImage(file);

                MessageFile f = new MessageFile();
                f.setFileUrl(fileUrl);
                f.setMessage(message);

                imageEntities.add(f);
            }

            fileRepository.saveAll(imageEntities);
        }

        MessageResponse messageResponse = MessageMapper.toMessageResponse(message);

        List<ConversationUser> participants = userRepository.findAllByConversation(cv);

        for (ConversationUser participant : participants) {
            String participantId = participant.getUserId().toString();

            messagingTemplate.convertAndSendToUser(
                    participantId,
                    "/queue/messages",
                    messageResponse
            );
        }

    }
}
