package com.backend.chat.dto;

import lombok.Data;

@Data
public class SummarizeRequest {
    private String roomId;
    private int limit = 30;
    private boolean forceRefresh = false;
}
