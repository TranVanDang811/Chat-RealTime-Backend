package com.backend.chat.common.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiErrorResponse> handleAppException(
            AppException ex,
            HttpServletRequest request
    ) {
        ErrorCode errorCode = ex.getErrorCode();

        return ResponseEntity
                .status(errorCode.getStatus())
                .body(ApiErrorResponse.builder()
                        .code(errorCode.getCode())
                        .message(errorCode.getMessage())
                        .path(request.getRequestURI())
                        .timestamp(java.time.LocalDateTime.now())
                        .build());
    }

    // ===== MongoDB Exception =====
    @ExceptionHandler(org.springframework.dao.DataAccessException.class)
    public ResponseEntity<ApiErrorResponse> handleDatabaseException(
            Exception ex,
            HttpServletRequest request
    ) {
        return ResponseEntity
                .status(ErrorCode.DATABASE_ERROR.getStatus())
                .body(ApiErrorResponse.builder()
                        .code(ErrorCode.DATABASE_ERROR.getCode())
                        .message(ErrorCode.DATABASE_ERROR.getMessage())
                        .path(request.getRequestURI())
                        .timestamp(java.time.LocalDateTime.now())
                        .build());
    }

    // ===== Validation =====
    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(
            org.springframework.web.bind.MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        String message = ex.getFieldError() != null && ex.getFieldError().getDefaultMessage() != null
                ? ex.getFieldError().getDefaultMessage()
                : "Validation failed for request fields";

        return ResponseEntity.badRequest().body(
                ApiErrorResponse.builder()
                        .code(ErrorCode.INVALID_REQUEST.getCode())
                        .message(message)
                        .path(request.getRequestURI())
                        .timestamp(java.time.LocalDateTime.now())
                        .build()
        );
    }

    // ===== Fallback =====
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleException(
            Exception ex,
            HttpServletRequest request
    ) {
        return ResponseEntity
                .status(ErrorCode.UNCATEGORIZED_EXCEPTION.getStatus())
                .body(ApiErrorResponse.builder()
                        .code(ErrorCode.UNCATEGORIZED_EXCEPTION.getCode())
                        .message(ErrorCode.UNCATEGORIZED_EXCEPTION.getMessage())
                        .path(request.getRequestURI())
                        .timestamp(java.time.LocalDateTime.now())
                        .build());
    }
}
