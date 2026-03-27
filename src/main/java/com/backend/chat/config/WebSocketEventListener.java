package com.backend.chat.config;

import com.backend.chat.common.enums.UserStatus;
import com.backend.chat.dto.UserPresence;
import com.backend.chat.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketEventListener {

    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    // ================= CONNECT =================
    @EventListener
    public void handleWebSocketConnectListener(SessionConnectEvent event) {

        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(event.getMessage(), StompHeaderAccessor.class);

        if (accessor == null) return;

        String userId = (String) accessor.getSessionAttributes().get("userId");
        if (userId == null) return;

        userRepository.findById(userId).ifPresent(user -> {

            user.setStatus(UserStatus.ONLINE);
            user.setLastSeen(LocalDateTime.now());
            userRepository.save(user);

            messagingTemplate.convertAndSend(
                    "/topic/presence",
                    UserPresence.builder()
                            .userId(userId)
                            .status(UserStatus.ONLINE)
                            .build()
            );
        });
    }

    // ================= DISCONNECT =================
    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {

        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(event.getMessage(), StompHeaderAccessor.class);

        if (accessor == null) return;

        String userId = (String) accessor.getSessionAttributes().get("userId");
        if (userId == null) return;

        userRepository.findById(userId).ifPresent(user -> {

            user.setStatus(UserStatus.OFFLINE);
            user.setLastSeen(LocalDateTime.now());
            userRepository.save(user);

            messagingTemplate.convertAndSend(
                    "/topic/presence",
                    UserPresence.builder()
                            .userId(userId)
                            .status(UserStatus.OFFLINE)
                            .build()
            );
        });
    }
}