package com.enterprise.admin.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 生成与解析工具。
 */
@Component
public class JwtTokenProvider {

    /** 签名密钥 */
    private final SecretKey secretKey;

    /** 有效期（秒） */
    private final long expireSeconds;

    /**
     * 构造 JWT 工具。
     *
     * @param secret        签名密钥，长度不少于 32 字节
     * @param expireSeconds 有效期（秒），默认 86400（24 小时）
     */
    public JwtTokenProvider(@Value("${jwt.secret}") String secret,
                            @Value("${jwt.expire-seconds:86400}") long expireSeconds) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expireSeconds = expireSeconds;
    }

    /**
     * 生成 JWT。
     *
     * @param userId       用户ID
     * @param username     用户名
     * @param tokenVersion 用户当前 token 版本号
     * @return JWT 字符串
     */
    public String generateToken(Long userId, String username, Integer tokenVersion) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + expireSeconds * 1000);
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .claim("ver", tokenVersion)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    /**
     * 解析并校验 JWT，签名或有效期不合法时抛出异常。
     *
     * @param token JWT 字符串
     * @return JWT 载荷
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 获取 token 有效期（秒）。
     *
     * @return 有效期秒数
     */
    public long getExpireSeconds() {
        return expireSeconds;
    }
}
