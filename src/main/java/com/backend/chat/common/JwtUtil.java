package com.backend.chat.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

@Component
public class JwtUtil {

    // ❌ Trước — secret quá ngắn (< 256 bits)
    // private final String SECRET_KEY = "mysecret";

    // ✅ Sau — phải >= 256 bits = 32 ký tự trở lên cho HS256
    //          hoặc >= 512 bits = 64 ký tự cho HS512
    @Value("${jwt.signerKey}")
    private String secretKey;

    private SecretKey getSigningKey() {
        byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes); // ✅ tự chọn algorithm phù hợp
    }

    public String extractUserId(String token) {
        return extractClaims(token).getSubject();
    }

    public String extractJwtId(String token) {
        return extractClaims(token).getId();
    }

    public Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}