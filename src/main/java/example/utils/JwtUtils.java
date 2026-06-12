package example.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtils {

    @Value("${jwt.secret}")
    private String jwtSecret;          // 至少256位密钥，例如：my-secret-key-my-secret-key-my-secret-key

    @Value("${jwt.expiration}")
    private int jwtExpirationMs;       // 令牌有效期，单位毫秒，默认 86400000 (24小时)

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    // 生成 JWT
    public String generateToken(String username,int level, String role) {
        return Jwts.builder()
                .subject(username)
                .claim("level",level)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(getSigningKey())
                .compact();
    }

    // 从 Token 中解析用户名
    public String getUsernameFromToken(String token) {
        return parseClaims(token).getSubject();
    }

    // 从 Token 中解析 level
    public int getLevelFromToken(String token) {
        return parseClaims(token).get("level", Integer.class);
    }

    // 从 Token 中解析角色
    public String getRoleFromToken(String token) {
        return parseClaims(token).get("role", String.class);
    }

    // 验证 Token 是否有效
    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
