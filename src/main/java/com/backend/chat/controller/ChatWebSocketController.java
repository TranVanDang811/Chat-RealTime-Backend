package com.backend.chat.controller;

import com.backend.chat.common.JwtUtil;
import com.backend.chat.dto.MessageResponse;
import com.backend.chat.dto.SendMessageRequest;
import com.backend.chat.entity.ChatRoom;
import com.backend.chat.repository.ChatRoomRepository;
import com.backend.chat.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final SimpMessagingTemplate messagingTemplate;
    private final ChatService chatService;
    private final ChatRoomRepository chatRoomRepository;

    @MessageMapping("/chat.send")
    public void sendMessage(@Payload SendMessageRequest request,
                            SimpMessageHeaderAccessor accessor) {

        String userId = (String) accessor.getSessionAttributes().get("userId");

        if (userId == null) {
            throw new RuntimeException("Unauthorized: no userId in session");
        }

        MessageResponse response = chatService.sendMessage(userId, request);
        response.setTempId(request.getTempId());

        // Broadcast cho room (người đang xem)
        messagingTemplate.convertAndSend(
                "/topic/room/" + request.getRoomId(),
                response
        );


        ChatRoom room = chatRoomRepository.findByRoomId(request.getRoomId());
        if (room != null) {
            room.getMemberIds().stream()
                    .filter(memberId -> !memberId.equals(userId))
                    .forEach(memberId -> {
                        Map<String, Object> notification = Map.of("type", "NEW_MESSAGE", "data", response);
                        // Send to user private queue (Secure)
                        messagingTemplate.convertAndSendToUser(
                                memberId,
                                "/queue/notifications",
                                notification
                        );
                        // Also broadcast to topic for backward compatibility
                        messagingTemplate.convertAndSend(
                                "/topic/user/" + memberId + "/notifications",
                                notification
                        );
                    });
        }
    }
}