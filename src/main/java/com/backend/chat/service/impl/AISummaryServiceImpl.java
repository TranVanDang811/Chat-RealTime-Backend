package com.backend.chat.service.impl;

import com.backend.chat.config.GeminiClient;
import com.backend.chat.entity.AIRequestLog;
import com.backend.chat.entity.ChatRoom;
import com.backend.chat.entity.ChatSummary;
import com.backend.chat.entity.Message;
import com.backend.chat.entity.User;
import com.backend.chat.repository.AIRequestLogRepository;
import com.backend.chat.repository.ChatRoomRepository;
import com.backend.chat.repository.ChatSummaryRepository;
import com.backend.chat.repository.MessageRepository;
import com.backend.chat.repository.UserRepository;
import com.backend.chat.service.AISummaryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AISummaryServiceImpl implements AISummaryService {

    private final MessageRepository messageRepository;
    private final ChatSummaryRepository chatSummaryRepository;
    private final AIRequestLogRepository aiRequestLogRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final UserRepository userRepository;
    private final GeminiClient geminiClient;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public ChatSummary summarizeRoom(String roomId, int limit) {
        return summarizeRoom(roomId, limit, false);
    }

    @Override
    public ChatSummary summarizeRoom(String roomId, int limit, boolean forceRefresh) {
        long start = System.currentTimeMillis();

        // 1. Tìm thông tin phòng
        ChatRoom room = chatRoomRepository.findByRoomId(roomId);
        if (room == null) {
            room = chatRoomRepository.findById(roomId).orElse(null);
        }

        // 2. Lấy messages từ database (lấy nhiều hơn limit một chút để trừ hao các tin nhắn bị xóa/thu hồi)
        int fetchSize = Math.max(limit * 2, 40);
        List<Message> rawMessages = messageRepository
                .findByRoomIdOrderByCreatedAtDesc(roomId, PageRequest.of(0, fetchSize));

        // 3. Lọc bỏ các tin nhắn không hợp lệ: đã xóa, đã thu hồi, hoặc rỗng
        List<Message> validMessages = rawMessages.stream()
                .filter(m -> m.getIsDeleted() == null || !m.getIsDeleted())
                .filter(m -> m.getIsRecalled() == null || !m.getIsRecalled())
                .filter(m -> m.getContent() != null && !m.getContent().trim().isEmpty()
                        && !"Tin nhắn đã được thu hồi".equalsIgnoreCase(m.getContent().trim()))
                .limit(limit)
                .collect(Collectors.toList());

        if (validMessages.isEmpty()) {
            return ChatSummary.builder()
                    .roomId(roomId)
                    .summary("Chưa có tin nhắn nào trong phòng để tóm tắt.")
                    .messageIds(List.of())
                    .model("gemini-2.5-flash")
                    .tokenUsed(0)
                    .createdAt(LocalDateTime.now())
                    .build();
        }

        List<String> currentValidMessageIds = validMessages.stream().map(Message::getId).toList();

        // 4. Cache check: Chỉ tái sử dụng nếu không forceRefresh, cùng tập tin nhắn hợp lệ, và mới tạo gần đây (< 5 phút)
        if (!forceRefresh) {
            Optional<ChatSummary> latest = chatSummaryRepository
                    .findTopByRoomIdOrderByCreatedAtDesc(roomId);

            if (latest.isPresent()) {
                ChatSummary existing = latest.get();
                if (existing.getMessageIds() != null
                        && existing.getMessageIds().equals(currentValidMessageIds)
                        && existing.getCreatedAt() != null
                        && existing.getCreatedAt().isAfter(LocalDateTime.now().minusMinutes(5))
                        && existing.getSummary() != null
                        && !existing.getSummary().contains("Một người khác")
                        && !existing.getSummary().contains("Unknown")) {
                    log.info("Returning cached AI summary for roomId={}", roomId);
                    return existing;
                }
            }
        }

        // 5. Chuẩn bị danh sách thành viên và tên hiển thị / biệt danh
        Set<String> participantIds = validMessages.stream()
                .map(Message::getSenderId)
                .filter(id -> id != null && !id.isBlank())
                .collect(Collectors.toSet());

        if (room != null && room.getMemberIds() != null) {
            participantIds.addAll(room.getMemberIds());
        }

        Map<String, User> userMap = userRepository.findAllById(participantIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u, (u1, u2) -> u1));

        Map<String, String> nicknames = (room != null && room.getNicknames() != null)
                ? room.getNicknames()
                : Collections.emptyMap();

        // Sắp xếp tin nhắn theo thứ tự thời gian tăng dần (từ cũ đến mới)
        Collections.reverse(validMessages);

        // 6. Xây dựng nội dung hội thoại với tên người nói rõ ràng
        String conversationContent = validMessages.stream().map(m -> {
            String senderId = m.getSenderId();
            User user = userMap.get(senderId);

            String baseName = (user != null && user.getFullName() != null && !user.getFullName().isBlank())
                    ? user.getFullName()
                    : (user != null && user.getUsername() != null ? user.getUsername() : "Thành viên");

            String displayName = baseName;
            if (nicknames.containsKey(senderId) && nicknames.get(senderId) != null && !nicknames.get(senderId).isBlank()) {
                displayName = nicknames.get(senderId) + " (" + baseName + ")";
            }

            String timeStr = m.getCreatedAt() != null ? m.getCreatedAt().format(TIME_FORMATTER) : "--:--";
            String cleanText = m.getContent().replace("<", "&lt;").replace(">", "&gt;").trim();

            return "[" + timeStr + "] " + displayName + ": " + cleanText;
        }).collect(Collectors.joining("\n"));

        // 7. Xây dựng prompt chuẩn xác ngăn ngừa nhầm lẫn vai vế
        String roomTitle = (room != null && room.getRoomName() != null && !room.getRoomName().isBlank())
                ? room.getRoomName()
                : "Cuộc trò chuyện";

        String prompt = """
                Bạn là một trợ lý AI thông minh chuyên phân tích và tóm tắt cuộc trò chuyện.
                Dưới đây là nội dung đoạn hội thoại trong phòng chat "%s":

                Quy tắc quan trọng:
                1. Cấu trúc mỗi dòng tin nhắn: [Thời gian] <Tên người nói>: <Nội dung phát biểu>.
                2. Hãy phân biệt RÕ RÀNG giữa "Người phát ngôn" (chủ thể) và "Người được nhắc tới / người nghe" (đối tượng). Tuyệt đối không nhầm lẫn vai vế, người hỏi - người trả lời, người nợ - chủ nợ, người tặng quà - người nhận quà, hay người giới thiệu - người được giới thiệu.
                3. Giữ nguyên và sử dụng chính xác tên của các thành viên trong hội thoại (không tự ý đổi tên người tham gia hoặc gọi chung chung là 'một người khác' khi đã có tên).
                4. Chỉ dựa trên dữ liệu có thật trong hội thoại, không suy diễn sai lệch hay bịa đặt.
                5. Tóm tắt súc tích, tự nhiên, nêu bật các ý chính theo cấu trúc:
                - **Chủ đề chính**: Tóm tắt tổng quan 1-2 câu.
                - **Diễn biến chi tiết**: Nêu rõ phát biểu/hành động của từng người (sử dụng đúng tên các thành viên).
                - **Kết luận / Ghi chú** (nếu có).

                <conversation>
                %s
                </conversation>
                """.formatted(roomTitle, conversationContent);

        // 8. Gọi Gemini AI
        String summaryText = geminiClient.summarize(prompt);
        long time = System.currentTimeMillis() - start;

        // 9. Lưu log AI request
        try {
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
        } catch (Exception e) {
            log.error("Failed to save AI request log: {}", e.getMessage());
        }

        // 10. Lưu tóm tắt mới vào database
        ChatSummary summary = ChatSummary.builder()
                .roomId(roomId)
                .summary(summaryText)
                .messageIds(currentValidMessageIds)
                .model("gemini-2.5-flash")
                .tokenUsed(0)
                .createdAt(LocalDateTime.now())
                .build();

        return chatSummaryRepository.save(summary);
    }
}
