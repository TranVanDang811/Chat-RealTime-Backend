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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Document(collection = "chat_rooms")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@CompoundIndex(name = "member_idx", def = "{'memberIds': 1}")
@CompoundIndex(name = "member_type_idx", def = "{'memberIds': 1, 'type': 1}")
public class ChatRoom {

    @Id
    private String id;

    private String roomId;

    private String roomName;

    private ChatRoomType type; // PRIVATE, GROUP

    @Builder.Default
    private Set<String> memberIds = new HashSet<>();

    @Builder.Default
    private Map<String, String> nicknames = new HashMap<>();

    private String lastMessageId;

    private LocalDateTime lastMessageAt;

    private LocalDateTime createdAt;
}