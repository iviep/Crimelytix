
package com.crimeheatmap.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtUtil {

    @Value("${app.jwt.secret:ChangeThisSecretToAStrongOne}")
    private String secret;

    @Value("${app.jwt.expirationMs:86400000}")
    private long expirationMs;

    public String generateToken(Long userId, String role) {
        return Jwts.builder()
                .claim("uid", userId)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(SignatureAlgorithm.HS256, secret.getBytes())
                .compact();
    }

    public Claims parseClaims(String token) {
        return Jwts.parser().setSigningKey(secret.getBytes()).parseClaimsJws(token).getBody();
    }

    public Long extractUserId(String token) {
        Claims c = parseClaims(token);
        Object uid = c.get("uid");
        if (uid instanceof Integer) return ((Integer) uid).longValue();
        if (uid instanceof Long) return (Long) uid;
        return Long.valueOf(uid.toString());
    }

    public String extractRole(String token) {
        Claims c = parseClaims(token);
        return (String) c.get("role");
    }
}
