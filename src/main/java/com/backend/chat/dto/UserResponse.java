package com.backend.chat.dto;

import com.backend.chat.common.enums.Role;
import com.backend.chat.common.enums.UserStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
public class UserResponse {

    private String id;
    private String username;
    private String email;
    private String avatar;
    private Set<String> roles;
    private UserStatus status;
    private Boolean isVerified;
    private Boolean isActive;
    private LocalDateTime lastSeen;
    private LocalDateTime createdAt;
}
