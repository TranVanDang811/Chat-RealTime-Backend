package com.backend.chat.auth.service;

public interface TokenCleanupService {
    void cleanUpExpiredTokens();
}
