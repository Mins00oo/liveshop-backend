package com.happysuju.global.exception;

/**
 * 비즈니스 규칙 위반 등 애플리케이션 정의 예외.
 * {@link GlobalExceptionHandler} 가 {@link ErrorCode} 기준으로 HTTP 상태/응답을 만든다.
 */
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
