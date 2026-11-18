package com.backend.chat.controller;

import com.backend.chat.dto.SummarizeRequest;
import com.backend.chat.entity.ChatSummary;
import com.backend.chat.service.AISummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
@RequiredArgsConstructor
public class AIWebSocketController {

    private final AISummaryService aiSummaryService;
    private final SimpMessagingTemplate messagingTemplate;
    @MessageMapping("/chat.summarize")
    public void summarize(@Payload SummarizeRequest request, SimpMessageHeaderAccessor accessor) {
        String userId = accessor.getUser().getName();
        try {
            messagingTemplate.convertAndSendToUser(
                    userId,
                    "/queue/summary",
                    Map.of("status", "LOADING", "message", "AI đang tóm tắt...")
            );

            ChatSummary summary = aiSummaryService.summarizeRoom(
                    request.getRoomId(),
                    request.getLimit(),
                    request.isForceRefresh()
            );


            messagingTemplate.convertAndSendToUser(
                    userId,
                    "/queue/summary",
                    Map.of(
                            "status", "DONE",
                            "data", Map.of("summary", summary != null ? summary.getSummary() : "Không có tóm tắt")
                    )
            );

        } catch (Exception e) {
            e.printStackTrace();
            messagingTemplate.convertAndSendToUser(
                    userId,
                    "/queue/summary",
                    Map.of("status", "ERROR", "message", e.getMessage())
            );
        }
    }
}