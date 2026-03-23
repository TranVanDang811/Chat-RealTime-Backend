package com.backend.chat.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    // ===== SYSTEM =====
    UNCATEGORIZED_EXCEPTION(9999, "Uncategorized error", HttpStatus.INTERNAL_SERVER_ERROR),

    // ===== AUTH =====
    UNAUTHENTICATED(1001, "Unauthenticated", HttpStatus.UNAUTHORIZED),
    INVALID_TOKEN(1002, "Invalid token", HttpStatus.UNAUTHORIZED),
    TOKEN_EXPIRED(1003, "Token expired", HttpStatus.UNAUTHORIZED),
    FORBIDDEN(1004, "Forbidden", HttpStatus.FORBIDDEN),
    TOKEN_GENERATION_FAILED(1005, "Token generation failed", HttpStatus.BAD_REQUEST),


    // ===== USER =====
    USER_NOT_FOUND(2001, "User not found", HttpStatus.NOT_FOUND),
    USER_ALREADY_EXISTS(2002, "User already exists", HttpStatus.BAD_REQUEST),

    // ===== CHAT =====
    ROOM_NOT_FOUND(3001, "Chat room not found", HttpStatus.NOT_FOUND),
    MESSAGE_NOT_FOUND(3002, "Message not found", HttpStatus.NOT_FOUND),
    NOT_IN_ROOM(3003, "User not in room", HttpStatus.FORBIDDEN),

    // ===== VALIDATION =====
    INVALID_REQUEST(4001, "Invalid request", HttpStatus.BAD_REQUEST),

    // ===== DATABASE (MongoDB) =====
    DATABASE_ERROR(5001, "Database error", HttpStatus.INTERNAL_SERVER_ERROR);

    private final int code;
    private final String message;
    private final HttpStatus status;

    ErrorCode(int code, String message, HttpStatus status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }
}