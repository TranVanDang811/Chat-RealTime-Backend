package com.backend.chat.config;

import com.backend.chat.auth.repository.InvalidatedTokenRepository;
import com.backend.chat.common.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtHandshakeInterceptor implements HandshakeInterceptor {

    private final JwtUtil jwtUtil;
    private final InvalidatedTokenRepository invalidatedTokenRepository;

    @Override
    public boolean beforeHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes) {

        log.info("=== WS Handshake request: {}", request.getURI());

        String token = extractTokenFromQuery(request.getURI().getQuery());

        if (token != null && !token.isBlank()) {
            try {
                String jwtId = jwtUtil.extractJwtId(token);
                if (jwtId != null && invalidatedTokenRepository.existsById(jwtId)) {
                    log.warn("=== WS Handshake REJECTED: Token is invalidated/logged out");
                    response.setStatusCode(HttpStatus.UNAUTHORIZED);
                    return false;
                }

                String userId = jwtUtil.extractUserId(token);
                log.info("=== WS Handshake OK, userId: {}", userId);
                attributes.put("userId", userId);
                return true;
            } catch (Exception e) {
                log.error("=== WS Handshake FAILED: {}", e.getMessage());
                response.setStatusCode(HttpStatus.UNAUTHORIZED);
                return false;
            }
        }

        log.warn("=== WS Handshake: no valid token in query");
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        return false;
    }

    private String extractTokenFromQuery(String query) {
        if (query == null || query.isBlank()) return null;
        for (String param : query.split("&")) {
            String[] pair = param.split("=", 2);
            if (pair.length == 2 && "token".equals(pair[0])) {
                return pair[1];
            }
        }
        return null;
    }

    @Override
    public void afterHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Exception exception) {
    }
}