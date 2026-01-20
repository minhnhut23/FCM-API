package com.project.fcm.conversation_service.configs;

import com.project.fcm.conversation_service.clients.ClubClientNoAuth;
import com.project.fcm.conversation_service.clients.UserClientNoAuth;
import com.project.fcm.conversation_service.dtos.responses.ClubResponse;
import com.project.fcm.conversation_service.dtos.responses.UserResponse;
import com.project.fcm.conversation_service.models.Conversation;
import com.project.fcm.conversation_service.models.Message;
import com.project.fcm.conversation_service.repositories.ConversationRepository;
import com.project.fcm.conversation_service.repositories.ConversationUserRepository;
import com.project.fcm.conversation_service.repositories.MessageRepository;
import com.project.fcm.conversation_service.seed.MessageData;
import lombok.AllArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@AllArgsConstructor
@Configuration
public class DataInitializer {

    private final UserClientNoAuth userClientNoAuth;
    private final ClubClientNoAuth clientNoAuth;

    @Bean
    CommandLineRunner initData(ConversationRepository conversationRepository, MessageRepository messageRepository, ConversationUserRepository userRepository) {
        return args -> {
            MessageData.sampleMessages().forEach(
                req -> {

                    ClubResponse club = clientNoAuth.getClubByName(req.getName());

                    Conversation cv = conversationRepository.findByName(club.getName())
                            .orElseThrow(() -> new RuntimeException("Conversation not found!"));

                    req.getMessages().forEach(
                            mes -> {

                                UserResponse user = userClientNoAuth.getUserByEmail(mes.getUserEmail());

                                userRepository.findByUserIdAndConversation(user.getId(), cv)
                                        .orElseThrow(() -> new RuntimeException("You are not in this Conversation!"));

                                if (messageRepository.existsBySenderIdAndContentAndConversation(
                                        user.getId(),
                                        mes.getMessage(),
                                        cv
                                )) {
                                    System.out.println(
                                            "User: " + user.getName()
                                                    + " already sent message '" + mes.getMessage()
                                                    + "' in this conversation, skipping..."
                                    );
                                    return;
                                }


                                Message message = new Message();
                                message.setSenderId(user.getId());
                                message.setContent(mes.getMessage());
                                message.setConversation(cv);

                                messageRepository.save(message);
                            }
                    );
                }
            );
        };
    }
}
