package com.backend.chat.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ChatMemberResponse {
    private String id;
    private String username;
    private String avatar;
    private String status; // ONLINE / OFFLINE
}