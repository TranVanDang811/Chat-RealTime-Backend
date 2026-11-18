package com.backend.chat.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMemberResponse {
    private String id;
    private String username;
    private String fullName;
    private String nickname;
    private String avatar;
    private String status; // ONLINE / OFFLINE
}