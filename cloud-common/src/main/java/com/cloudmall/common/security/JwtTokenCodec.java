package com.cloudmall.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

/**
 * JWT 签发与验证的共享实现，确保用户服务和网关使用相同的 Claim 与签名规则。
 */
public class JwtTokenCodec {

    public static final String USER_ID_CLAIM = "userId";

    private final SecretKey signingKey;
    private final String issuer;
    private final Duration expiration;

    public JwtTokenCodec(String base64Secret, String issuer, Duration expiration) {
        if (base64Secret == null || base64Secret.isBlank()) {
            throw new IllegalArgumentException("JWT 密钥不能为空");
        }
        if (issuer == null || issuer.isBlank()) {
            throw new IllegalArgumentException("JWT issuer 不能为空");
        }
        if (expiration == null || expiration.isZero() || expiration.isNegative()) {
            throw new IllegalArgumentException("JWT 过期时间必须大于 0");
        }
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(base64Secret));
        this.issuer = issuer;
        this.expiration = expiration;
    }

    public String generate(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("JWT userId 必须为正数");
        }
        Instant issuedAt = Instant.now();
        return Jwts.builder()
                .issuer(issuer)
                .subject(userId.toString())
                .claim(USER_ID_CLAIM, userId)
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(issuedAt.plus(expiration)))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    public Long parseUserId(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        Object userIdClaim = claims.get(USER_ID_CLAIM);
        if (!(userIdClaim instanceof Number userId) || userId.longValue() <= 0) {
            throw new IllegalArgumentException("JWT 缺少合法 userId");
        }
        return userId.longValue();
    }
}
