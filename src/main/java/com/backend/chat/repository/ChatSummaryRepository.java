package com.backend.chat.repository;

import com.backend.chat.entity.ChatSummary;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ChatSummaryRepository extends MongoRepository<ChatSummary, String> {

    // Lấy summary mới nhất của room
    Optional<ChatSummary> findTopByRoomIdOrderByCreatedAtDesc(String roomId);

    // Lấy tất cả summary theo room
    List<ChatSummary> findByRoomIdOrderByCreatedAtDesc(String roomId);
}
