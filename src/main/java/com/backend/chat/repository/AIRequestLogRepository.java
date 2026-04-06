package com.backend.chat.repository;


import com.backend.chat.entity.AIRequestLog;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AIRequestLogRepository extends MongoRepository<AIRequestLog, String> {

    // Lấy log theo room
    List<AIRequestLog> findByRoomIdOrderByCreatedAtDesc(String roomId);
}
