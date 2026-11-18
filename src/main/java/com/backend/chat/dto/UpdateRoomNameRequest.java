package com.backend.chat.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateRoomNameRequest {
    @NotBlank(message = "Room ID is required")
    private String roomId;

    @NotBlank(message = "Room name cannot be blank")
    private String roomName;
}
