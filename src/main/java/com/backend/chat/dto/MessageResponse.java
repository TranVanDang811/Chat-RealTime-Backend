package com.backend.chat.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class MessageResponse {

    private String id;
    private String roomId;

    private String senderId;
    private String senderName;
    private String senderAvatar;

    private String content;
    private String type;

    private Boolean isMine;
    private Boolean isSeen;

    private LocalDateTime createdAt;
}
