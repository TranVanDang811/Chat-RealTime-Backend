package com.backend.chat.service;

import com.backend.chat.entity.ChatSummary;

public interface AISummaryService {
    ChatSummary summarizeRoom(String roomId, int limit);
}
