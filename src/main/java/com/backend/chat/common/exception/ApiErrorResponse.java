package com.backend.chat.common.exception;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ApiErrorResponse {

    private int code;
    private String message;
    private String path;
    private LocalDateTime timestamp;
}
