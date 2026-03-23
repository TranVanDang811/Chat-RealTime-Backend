package com.backend.chat.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "ai_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIRequestLog {

    @Id
    private String id;

    private String roomId;

    private String request;

    private String response;

    private Integer tokens;

    private Long responseTimeMs;

    private LocalDateTime createdAt;
}