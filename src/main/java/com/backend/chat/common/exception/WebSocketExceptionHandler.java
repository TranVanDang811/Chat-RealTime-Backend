package com.backend.chat.common.exception;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WebSocketExceptionHandler {

    private final SimpMessagingTemplate messagingTemplate;

    public void handleException(String userId, AppException ex) {

        ErrorCode errorCode = ex.getErrorCode();

        ApiErrorResponse error = ApiErrorResponse.builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .timestamp(java.time.LocalDateTime.now())
                .build();


        messagingTemplate.convertAndSendToUser(
                userId,
                "/queue/errors",
                error
        );
    }
}
