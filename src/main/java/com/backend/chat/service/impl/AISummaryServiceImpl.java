package com.backend.chat.service.impl;

import com.backend.chat.config.GeminiClient;
import com.backend.chat.entity.AIRequestLog;
import com.backend.chat.entity.ChatSummary;
import com.backend.chat.entity.Message;
import com.backend.chat.repository.AIRequestLogRepository;
import com.backend.chat.repository.ChatSummaryRepository;
import com.backend.chat.repository.MessageRepository;
import com.backend.chat.service.AISummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AISummaryServiceImpl implements AISummaryService {

    private final MessageRepository messageRepository;
    private final ChatSummaryRepository chatSummaryRepository;
    private final AIRequestLogRepository aiRequestLogRepository;
    private final GeminiClient geminiClient;

    @Override
    public ChatSummary summarizeRoom(String roomId, int limit) {

        long start = System.currentTimeMillis();

        // 1. Cache
        Optional<ChatSummary> latest = chatSummaryRepository
                .findTopByRoomIdOrderByCreatedAtDesc(roomId);

        if (latest.isPresent()) return latest.get();

        // 2. Lấy message
        List<Message> messages = messageRepository
                .findByRoomIdOrderByCreatedAtDesc(roomId, PageRequest.of(0, limit));

        Collections.reverse(messages);

        // 3. Build content
        String content = messages.stream()
                .filter(m -> m.getContent() != null && !m.getContent().isBlank())
                .map(m -> m.getSenderId() + ": " + m.getContent())
                .collect(Collectors.joining("\n"));

        // 4. Prompt
        String prompt = """
                Tóm tắt cuộc hội thoại sau:
                - Ngắn gọn
                - Rõ ý chính
                - Nếu có quyết định thì liệt kê

                Nội dung:
                """ + content;

        // 5. Call AI
        String summaryText = geminiClient.summarize(prompt);

        long time = System.currentTimeMillis() - start;

        // 6. Log
        aiRequestLogRepository.save(
                AIRequestLog.builder()
                        .roomId(roomId)
                        .request(prompt)
                        .response(summaryText)
                        .tokens(0)
                        .responseTimeMs(time)
                        .createdAt(LocalDateTime.now())
                        .build()
        );

        // 7. Save summary
        ChatSummary summary = ChatSummary.builder()
                .roomId(roomId)
                .summary(summaryText)
                .messageIds(messages.stream().map(Message::getId).toList())
                .model("gemini-2.5-flash")
                .tokenUsed(0)
                .createdAt(LocalDateTime.now())
                .build();

        return chatSummaryRepository.save(summary);
    }
}