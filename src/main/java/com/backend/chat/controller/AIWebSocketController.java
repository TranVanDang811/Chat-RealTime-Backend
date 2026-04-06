package com.backend.chat.controller;

import com.backend.chat.dto.SummarizeRequest;
import com.backend.chat.entity.ChatSummary;
import com.backend.chat.service.AISummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
@RequiredArgsConstructor
public class AIWebSocketController {

    private final AISummaryService aiSummaryService;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.summarize")
    public void summarize(@Payload SummarizeRequest request) {

        try {
            // 🔥 gửi trạng thái loading trước
            messagingTemplate.convertAndSend(
                    "/topic/room/" + request.getRoomId() + "/summary",
                    Map.of(
                            "status", "LOADING",
                            "message", "AI đang tóm tắt..."
                    )
            );

            // 🧠 gọi AI
            ChatSummary summary = aiSummaryService
                    .summarizeRoom(request.getRoomId(), request.getLimit());

            // ✅ gửi kết quả
            messagingTemplate.convertAndSend(
                    "/topic/room/" + request.getRoomId() + "/summary",
                    Map.of(
                            "status", "DONE",
                            "data", summary
                    )
            );

        } catch (Exception e) {

            // ❌ gửi lỗi
            messagingTemplate.convertAndSend(
                    "/topic/room/" + request.getRoomId() + "/summary",
                    Map.of(
                            "status", "ERROR",
                            "message", e.getMessage()
                    )
            );
        }
    }
}