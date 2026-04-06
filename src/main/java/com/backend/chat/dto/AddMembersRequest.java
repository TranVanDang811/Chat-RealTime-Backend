package com.backend.chat.dto;

import lombok.Data;

import java.util.List;

@Data
public class AddMembersRequest {
    private List<String> memberIds;
}