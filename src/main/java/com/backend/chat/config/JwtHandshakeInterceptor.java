package com.backend.chat.config;

import com.backend.chat.auth.service.AuthenticationService;
import com.backend.chat.common.JwtUtil;
import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.security.Principal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtHandshakeInterceptor implements HandshakeInterceptor {

    private final JwtUtil jwtUtil;

    @Override
    public boolean beforeHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes) {

        log.info("=== WS Handshake request: {}", request.getURI()); // ✅

        String query = request.getURI().getQuery();

        if (query != null && query.contains("token=")) {
            String token = query.replace("token=", "");
            try {
                String userId = jwtUtil.extractUserId(token);
                log.info("=== WS Handshake OK, userId: {}", userId); // ✅
                attributes.put("userId", userId);
                return true;
            } catch (Exception e) {
                log.error("=== WS Handshake FAILED: {}", e.getMessage()); // ✅
                response.setStatusCode(HttpStatus.UNAUTHORIZED);
                return false;
            }
        }

        log.warn("=== WS Handshake: no token in query"); // ✅
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        return false;
    }

    @Override
    public void afterHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Exception exception) {
        // không cần làm gì
    }
}