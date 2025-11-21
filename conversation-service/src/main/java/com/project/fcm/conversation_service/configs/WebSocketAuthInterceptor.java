package com.project.fcm.conversation_service.configs;

import com.project.fcm.conversation_service.utils.BlacklistService;
import com.project.fcm.conversation_service.utils.JwtService;
import com.project.fcm.notification_service.utils.BlacklistService;
import com.project.fcm.notification_service.utils.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import java.security.Principal;

@Component
@RequiredArgsConstructor
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;
    private final BlacklistService blacklistService;

    private static class SimplePrincipal implements Principal {
        private final String name;
        public SimplePrincipal(String name) { this.name = name; }
        @Override
        public String getName() { return name; }
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {

            Principal principal = getAuthenticatedPrincipal(accessor);

            if (principal != null) {
                accessor.setUser(principal);
            } else {
                throw new MessagingException("Authentication Failed: Invalid or missing token.");
            }
        }
        return message;
    }

    private Principal getAuthenticatedPrincipal(StompHeaderAccessor accessor) {
        String authHeader = accessor.getFirstNativeHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7).trim();

            if (!jwtService.isTokenValid(token)) {
                return null;
            }

            if (blacklistService.isBlacklisted(token)) {
                return null;
            }

            String userId = jwtService.extractUserId(token);

            if (userId != null) {
                return new SimplePrincipal(userId);
            }
        }
        return null;
    }
}
