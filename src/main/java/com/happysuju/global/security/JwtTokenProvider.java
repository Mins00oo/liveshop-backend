package com.happysuju.global.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

/**
 * JWT 발급/검증. HS256. 관리자 토큰 전용.
 * subject = admin id, claims: email, role(ROLE_ADMIN 고정).
 */
@Component
public class JwtTokenProvider {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenProvider.class);
    private static final String CLAIM_ROLE = "role";
    private static final String CLAIM_EMAIL = "email";
    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    private final SecretKey key;
    private final long accessExpMillis;

    public JwtTokenProvider(JwtProperties properties) {
        this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
        this.accessExpMillis = (long) properties.accessExpMin() * 60 * 1000;
    }

    /** 관리자 액세스 토큰 발급. */
    public String createAdminToken(Long adminId, String email) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + accessExpMillis);
        return Jwts.builder()
                .subject(String.valueOf(adminId))
                .claim(CLAIM_EMAIL, email)
                .claim(CLAIM_ROLE, ROLE_ADMIN)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
    }

    /** 만료(초) — 클라이언트 편의용. */
    public long getAccessExpiresInSeconds() {
        return accessExpMillis / 1000;
    }

    /** 토큰 검증 후 Authentication 생성. 유효하지 않으면 null. */
    public UsernamePasswordAuthenticationToken getAuthentication(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            String role = claims.get(CLAIM_ROLE, String.class);
            String email = claims.get(CLAIM_EMAIL, String.class);
            var authorities = List.of(new SimpleGrantedAuthority(role != null ? role : ROLE_ADMIN));
            AdminPrincipal principal = new AdminPrincipal(Long.valueOf(claims.getSubject()), email);
            return new UsernamePasswordAuthenticationToken(principal, token, authorities);
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Invalid JWT: {}", e.getMessage());
            return null;
        }
    }

    /** 인증 주체(관리자). SecurityContext principal 로 저장된다. */
    public record AdminPrincipal(Long id, String email) {
    }
}
