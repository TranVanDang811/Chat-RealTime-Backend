package com.backend.chat.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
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
    private Boolean isRecalled;

    private LocalDateTime createdAt;
    private String tempId;
}
