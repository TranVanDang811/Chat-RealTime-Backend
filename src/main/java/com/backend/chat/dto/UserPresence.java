package com.backend.chat.dto;

import com.backend.chat.common.enums.UserStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserPresence {
    private String userId;
    private UserStatus status;
}
