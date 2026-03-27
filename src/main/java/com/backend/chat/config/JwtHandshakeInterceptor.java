package com.backend.chat.config;

import com.backend.chat.auth.service.AuthenticationService;
import lombok.RequiredArgsConstructor;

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
public class JwtHandshakeInterceptor implements HandshakeInterceptor {

    private final AuthenticationService authenticationService;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request,
                                   ServerHttpResponse response,
                                   WebSocketHandler wsHandler,
                                   Map<String, Object> attributes) {

        String token = getToken(request);
        if (token == null) return false;

        try {
            var jwt = authenticationService.verifyToken(token, false);

            String userId = jwt.getJWTClaimsSet().getSubject();
            attributes.put("userId", userId);

            return true;

        } catch (Exception e) {
            return false;
        }
    }


    public Principal determineUser(ServerHttpRequest request, WebSocketHandler wsHandler, Map<String, Object> attributes) {
        String username = (String) attributes.get("username");
        return new UsernamePasswordAuthenticationToken(username, null, List.of());
    }

    private String getToken(ServerHttpRequest request) {
        String query = request.getURI().getQuery();
        if (query == null) return null;

        return Arrays.stream(query.split("&"))
                .filter(p -> p.startsWith("token="))
                .map(p -> p.substring(6))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void afterHandshake(ServerHttpRequest request,
                               ServerHttpResponse response,
                               WebSocketHandler wsHandler,
                               Exception exception) {

    }
}