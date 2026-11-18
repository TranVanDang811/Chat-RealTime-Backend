package com.backend.chat.repository;

import com.backend.chat.entity.ChatSummary;
import org.springframework.data.mongodb.repository.MongoRepository;


import java.util.Optional;

public interface ChatSummaryRepository extends MongoRepository<ChatSummary, String> {

    // Lấy summary mới nhất của room
    Optional<ChatSummary> findTopByRoomIdOrderByCreatedAtDesc(String roomId);

    // Xóa summary khi có tin nhắn bị thu hồi hoặc reset
    void deleteByRoomId(String roomId);
}
