package com.happysuju.domain.admin.dto;

/**
 * 관리자 로그인 응답(액세스 토큰).
 *
 * @param accessToken JWT 액세스 토큰
 * @param tokenType   토큰 타입(항상 "Bearer")
 * @param expiresIn   만료까지 남은 시간(초)
 * @param name        관리자 표시명
 */
public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        String name
) {
    public static LoginResponse of(String accessToken, long expiresIn, String name) {
        return new LoginResponse(accessToken, "Bearer", expiresIn, name);
    }
}
