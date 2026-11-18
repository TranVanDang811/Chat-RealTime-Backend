package com.backend.chat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.Set;

@Data
public class CreateRoomRequest {
    private String roomId;

    @NotBlank(message = "Room name cannot be blank")
    private String roomName;

    @NotEmpty(message = "Room must contain at least one member")
    private Set<String> memberIds;
}
