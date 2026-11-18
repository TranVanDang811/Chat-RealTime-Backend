package com.backend.chat.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class AddMembersRequest {
    @NotEmpty(message = "Member IDs list cannot be empty")
    private List<String> memberIds;
}