package com.happysuju.global.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * jwt.* 프로퍼티 바인딩.
 *
 * <pre>
 * jwt:
 *   secret: ${JWT_SECRET}
 *   access-exp-min: ${JWT_ACCESS_EXP_MIN:120}
 * </pre>
 *
 * @param secret       HS256 서명 키(Base64 아님, 원문 바이트 사용). 32바이트 이상 권장.
 * @param accessExpMin 액세스 토큰 만료(분). 기본 120.
 */
@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
        String secret,
        int accessExpMin
) {
}
