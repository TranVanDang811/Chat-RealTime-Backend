package com.backend.chat.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FriendResponse {
    private String id;
    private UserResponse user;
}