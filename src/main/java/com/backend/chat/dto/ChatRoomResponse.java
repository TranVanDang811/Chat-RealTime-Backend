package com.backend.chat.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
@Builder
public class ChatRoomResponse {

    private String roomId;

    private String roomName;
    private String type;
    private List<ChatMemberResponse> members;
    private String tempId;
    private String lastMessage;
    private LocalDateTime lastMessageTime;

    private Integer unreadCount;
}
