package com.backend.chat.entity;

import com.backend.chat.common.enums.MessageStatusType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "message_status")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@CompoundIndex(name = "message_user_idx", def = "{'messageId': 1, 'userId': 1}")

public class MessageStatus {

    @Id
    private String id;

    private String messageId;

    private String userId;

    private MessageStatusType status; // SENT, DELIVERED, SEEN

    private LocalDateTime updatedAt;
}
