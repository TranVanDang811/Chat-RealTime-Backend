package com.backend.chat.dto;

import com.backend.chat.common.enums.Role;
import com.backend.chat.common.enums.UserStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UserResponse {

    private String id;
    private String username;
    private String email;
    private String avatar;
    private Role role;
    private UserStatus status;
    private Boolean isVerified;
    private Boolean isActive;
    private LocalDateTime lastSeen;
    private LocalDateTime createdAt;
}
