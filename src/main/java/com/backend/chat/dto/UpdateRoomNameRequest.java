package com.backend.chat.dto;

import lombok.Data;

@Data
public class UpdateRoomNameRequest {
    private String roomId;
    private String roomName;
}
