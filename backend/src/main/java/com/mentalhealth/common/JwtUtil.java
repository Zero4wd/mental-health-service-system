package com.mentalhealth.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具类：生成与解析 token（含 userId、role、过期时间）
 */
@Component
public class JwtUtil {

    // 优先读取环境变量 JWT_SECRET，不存在则用配置文件值
    // 生产部署示例：export JWT_SECRET=your-production-secret-here
    private final String secret = System.getenv("JWT_SECRET") != null
            ? System.getenv("JWT_SECRET")
            : "mental-health-system-secret-key-2026-0808-marvis-mentalhealth";

    @Value("${jwt.expire:86400000}")
    private long expire;

    private SecretKey key() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /** 生成 token */
    public String generateToken(Long userId, String role) {
        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expire))
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }

    /** 解析 token，失败抛异常 */
    public Claims parseToken(String token) {
        return Jwts.parserBuilder().setSigningKey(key()).build().parseClaimsJws(token).getBody();
    }

    public Long getUserId(String token) {
        return Long.valueOf(parseToken(token).getSubject());
    }

    public String getRole(String token) {
        return parseToken(token).get("role", String.class);
    }

    /** token 签发时间（毫秒），用于密码变更后的 token 失效校验 */
    public long getIssuedAt(String token) {
        return parseToken(token).getIssuedAt().getTime();
    }
}
