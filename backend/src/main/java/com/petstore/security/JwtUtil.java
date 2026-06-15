package com.petstore.security;

import com.petstore.mapper.TokenBlacklistMapper;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * JWT 工具类
 * 负责 Token 的生成、解析和校验
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    private final TokenBlacklistMapper tokenBlacklistMapper;

    /**
     * 获取签名密钥（HMAC-SHA256）
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    /**
     * 生成 JWT Token
     *
     * @param accountId 用户ID
     * @param username  用户名（用于显示）
     * @return JWT Token 字符串
     */
    public String generateToken(Integer accountId, String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .setSubject(String.valueOf(accountId))
                .claim("username", username)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 从 Token 中解析用户ID
     *
     * @param token JWT Token
     * @return 用户ID
     */
    public Integer getAccountIdFromToken(String token) {
        return Integer.valueOf(parseClaims(token).getSubject());
    }

    /**
     * 从 Token 中解析用户名
     */
    public String getUsernameFromToken(String token) {
        return parseClaims(token).get("username", String.class);
    }

    /**
     * 校验 Token 是否有效（含黑名单检查）
     *
     * @param token JWT Token
     * @return true=有效, false=无效/已过期/已被撤销
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = parseClaims(token);
            // 对 Token 做 SHA-256 哈希再查黑名单，而非直接存原始 Token，降低数据库泄露风险
            String hash = sha256(token);
            if (tokenBlacklistMapper.countByHash(hash) > 0) {
                log.warn("JWT Token 已被撤销");
                return false;
            }
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("JWT Token 已过期: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.warn("JWT Token 不支持的格式: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.warn("JWT Token 格式错误: {}", e.getMessage());
        } catch (SecurityException e) {
            log.warn("JWT Token 签名无效: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.warn("JWT Token 为空: {}", e.getMessage());
        }
        return false;
    }

    /**
     * 将 Token 加入黑名单（登出时调用）
     */
    public void blacklistToken(String token) {
        try {
            Claims claims = parseClaims(token);
            String hash = sha256(token);
            LocalDateTime expiry = LocalDateTime.ofInstant(
                    claims.getExpiration().toInstant(), ZoneId.systemDefault());
            tokenBlacklistMapper.insertIgnore(hash, expiry);
            log.info("Token 已加入黑名单");
        } catch (Exception e) {
            log.warn("加入黑名单失败: {}", e.getMessage());
        }
    }

    /**
     * 计算 SHA-256 哈希
     */
    private String sha256(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    /**
     * 解析 Claims（内部使用）
     */
    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
