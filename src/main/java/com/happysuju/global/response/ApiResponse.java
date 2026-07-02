package com.happysuju.global.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.OffsetDateTime;

/**
 * 공통 API 응답 형태.
 *
 * <pre>{@code
 * {
 *   "success": true,
 *   "code": "OK",
 *   "message": null,
 *   "data": { ... },
 *   "timestamp": "2026-07-02T12:34:56.789+09:00"
 * }
 * }</pre>
 *
 * 성공: {@link #ok(Object)} / {@link #ok()}
 * 실패: {@link #error(String, String)}
 */
@JsonInclude(JsonInclude.Include.ALWAYS)
public record ApiResponse<T>(
        boolean success,
        String code,
        String message,
        T data,
        OffsetDateTime timestamp
) {

    private static final String CODE_OK = "OK";

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, CODE_OK, null, data, OffsetDateTime.now());
    }

    public static ApiResponse<Void> ok() {
        return new ApiResponse<>(true, CODE_OK, null, null, OffsetDateTime.now());
    }

    public static <T> ApiResponse<T> error(String code, String message) {
        return new ApiResponse<>(false, code, message, null, OffsetDateTime.now());
    }
}
