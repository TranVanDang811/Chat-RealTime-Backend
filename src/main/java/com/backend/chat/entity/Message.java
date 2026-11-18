package com.backend.chat.entity;

import com.backend.chat.common.enums.MessageType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "messages")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@CompoundIndexes({
        @CompoundIndex(name = "room_created_idx", def = "{'roomId': 1, 'createdAt': -1}"),
})
public class Message {

    @Id
    private String id;

    private String roomId;

    private String senderId;

    private String content;

    private MessageType type; // TEXT, IMAGE, FILE, SYSTEM

    private List<String> attachments;

    private String replyToMessageId;

    private Boolean isDeleted;

    private Boolean isRecalled;

    private LocalDateTime createdAt;
}
