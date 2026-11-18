package com.backend.chat.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class GeminiClient {

    private final WebClient webClient;
    private final GeminiConfig config;

    public String summarize(String prompt) {
        if (config.getApiKey() == null || config.getApiKey().isBlank()) {
            log.warn("Gemini API key is not configured.");
            return "Không thể tóm tắt do chưa cấu hình Gemini API Key.";
        }

        Map<String, Object> body = Map.of(
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of("text", prompt)
                                )
                        )
                )
        );

        try {
            Map<?, ?> response = webClient.post()
                    .uri("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + config.getApiKey())
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .timeout(Duration.ofSeconds(15))
                    .block();

            if (response == null || !response.containsKey("candidates")) {
                return "Không thể tạo tóm tắt từ Gemini AI (Phản hồi rỗng).";
            }

            List<?> candidates = (List<?>) response.get("candidates");
            if (candidates == null || candidates.isEmpty()) {
                return "Không có nội dung tóm tắt phù hợp.";
            }

            Map<?, ?> first = (Map<?, ?>) candidates.get(0);
            Map<?, ?> content = (Map<?, ?>) first.get("content");
            if (content == null || !content.containsKey("parts")) {
                return "Không thể đọc nội dung tóm tắt từ AI.";
            }

            List<?> parts = (List<?>) content.get("parts");
            if (parts == null || parts.isEmpty()) {
                return "Nội dung tóm tắt rỗng.";
            }

            Map<?, ?> firstPart = (Map<?, ?>) parts.get(0);
            return (String) firstPart.get("text");
        } catch (Exception e) {
            log.error("Lỗi khi gọi Gemini AI: {}", e.getMessage(), e);
            return "Lỗi trong quá trình xử lý tóm tắt bằng AI: " + e.getMessage();
        }
    }
}