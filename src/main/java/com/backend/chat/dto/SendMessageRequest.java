package com.backend.chat.dto;

import lombok.Data;

@Data
public class SendMessageRequest {
    private String roomId;
    private String content;
    private String type;
    private String replyToMessageId;
}
