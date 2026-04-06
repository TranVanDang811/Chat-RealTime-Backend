package com.backend.chat.dto;

import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
public class CreateRoomRequest {
    private String roomId;
    private String roomName;
    private Set<String> memberIds;
}
