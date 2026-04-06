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
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketEventListener {

    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final Map<String, Integer> userSessions = new ConcurrentHashMap<>();
    // ================= CONNECT =================
    @EventListener
    public void handleWebSocketConnectListener(SessionConnectEvent event) {

        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(event.getMessage(), StompHeaderAccessor.class);

        if (accessor == null) return;

        String userId = (String) accessor.getSessionAttributes().get("userId");
        if (userId == null) return;

        userSessions.merge(userId, 1, Integer::sum);

        // chỉ ONLINE khi là connection đầu tiên
        if (userSessions.get(userId) == 1) {
            updateUserStatus(userId, UserStatus.ONLINE);
        }
    }

    // ================= DISCONNECT =================
    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {

        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(event.getMessage(), StompHeaderAccessor.class);

        if (accessor == null) return;

        String userId = (String) accessor.getSessionAttributes().get("userId");
        if (userId == null) return;

        userSessions.computeIfPresent(userId, (id, count) -> count - 1);

        if (userSessions.getOrDefault(userId, 0) <= 0) {
            userSessions.remove(userId);
            updateUserStatus(userId, UserStatus.OFFLINE);
        }
    }

    private void updateUserStatus(String userId, UserStatus status) {

        userRepository.findById(userId).ifPresent(user -> {

            user.setStatus(status);
            user.setLastSeen(LocalDateTime.now());
            userRepository.save(user);

            messagingTemplate.convertAndSend(
                    "/topic/presence",
                    UserPresence.builder()
                            .userId(userId)
                            .status(status)
                            .build()
            );
        });
    }
}