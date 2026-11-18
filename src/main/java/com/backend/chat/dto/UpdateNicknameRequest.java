package com.backend.chat.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateNicknameRequest {
    @NotBlank
    private String roomId;

    @NotBlank
    private String targetUserId;

    private String nickname;
}
