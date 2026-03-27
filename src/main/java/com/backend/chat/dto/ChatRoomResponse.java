package com.backend.chat.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
public class ChatRoomResponse {

    private String roomId;

    private Set<String> memberIds;

    private String lastMessage;
    private LocalDateTime lastMessageTime;

    private Integer unreadCount;
}
