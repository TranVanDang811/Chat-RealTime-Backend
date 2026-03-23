package com.backend.chat.entity;

import com.backend.chat.common.enums.ChatRoomType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "chat_rooms")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@CompoundIndex(name = "member_idx", def = "{'memberIds': 1}")
public class ChatRoom {

    @Id
    private String id;

    private String name;

    private ChatRoomType type; // PRIVATE, GROUP

    private List<String> memberIds;

    private String lastMessageId;

    private LocalDateTime lastMessageAt;

    private LocalDateTime createdAt;
}