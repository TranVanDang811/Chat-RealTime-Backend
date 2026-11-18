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
    CANNOT_ADD_MEMBER_TO_PRIVATE_ROOM(
            3004,
            "Cannot add members to private chat",
            HttpStatus.FORBIDDEN
    ),
    ALL_USERS_ALREADY_IN_ROOM(
            3005,
            "All users are already in the room",
            HttpStatus.BAD_REQUEST
    ),
    CANNOT_RENAME_PRIVATE_ROOM(
            3006,
            "Cannot rename private chat",
            HttpStatus.FORBIDDEN
    ),
    CANNOT_ADD_YOURSELF(
            3007,
            "Cannot add yourself",
            HttpStatus.BAD_REQUEST
    ),
    FRIEND_REQUEST_ALREADY_EXISTS(
            3008,
            "Friend request already exists",
            HttpStatus.CONFLICT
    ),
    MESSAGE_RECALL_EXPIRED(
            3009,
            "Tin nhắn đã quá 24h, không thể thu hồi",
            HttpStatus.BAD_REQUEST
    ),
    NOT_MESSAGE_SENDER(
            3010,
            "Bạn chỉ có thể thu hồi tin nhắn của chính mình",
            HttpStatus.FORBIDDEN
    ),

    // ===== VALIDATION =====
    INVALID_REQUEST(4001, "Invalid request", HttpStatus.BAD_REQUEST),
    FILE_TOO_LARGE(
            4002,
            "File size exceeds limit",
            HttpStatus.BAD_REQUEST
    ),

    INVALID_FILE_TYPE(
            4003,
            "Invalid file type",
            HttpStatus.BAD_REQUEST
    ),
    NOT_FOUND(4004, "Not found", HttpStatus.NOT_FOUND),
    NOT_ALLOWED(4005, "Not allowed", HttpStatus.FORBIDDEN),
    // ===== DATABASE (MongoDB) =====
    DATABASE_ERROR(5001, "Database error", HttpStatus.INTERNAL_SERVER_ERROR),
    UPLOAD_FAILED(
    5002,
            "Upload failed due to server error",
    HttpStatus.INTERNAL_SERVER_ERROR
    ),

    ;

    private final int code;
    private final String message;
    private final HttpStatus status;

    ErrorCode(int code, String message, HttpStatus status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }
}