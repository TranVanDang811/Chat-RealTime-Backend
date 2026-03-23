package com.backend.chat.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "chat_summaries")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatSummary {

    @Id
    private String id;

    private String roomId;

    private String summary;

    private List<String> messageIds;

    private String model; // GPT-4, Claude,...

    private Integer tokenUsed;

    private LocalDateTime createdAt;
}
