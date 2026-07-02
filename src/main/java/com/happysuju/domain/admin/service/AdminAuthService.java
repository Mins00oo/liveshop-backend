package com.happysuju.domain.admin.service;

import com.happysuju.domain.admin.dto.AdminUser;
import com.happysuju.domain.admin.dto.LoginRequest;
import com.happysuju.domain.admin.dto.LoginResponse;
import com.happysuju.domain.admin.mapper.AdminUserMapper;
import com.happysuju.global.exception.BusinessException;
import com.happysuju.global.exception.ErrorCode;
import com.happysuju.global.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 관리자 인증: 이메일 조회 → BCrypt 검증 → JWT 발급.
 */
@Service
public class AdminAuthService {

    private final AdminUserMapper adminUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public AdminAuthService(AdminUserMapper adminUserMapper,
                            PasswordEncoder passwordEncoder,
                            JwtTokenProvider tokenProvider) {
        this.adminUserMapper = adminUserMapper;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        AdminUser admin = adminUserMapper.findByEmail(request.email());
        if (admin == null || !passwordEncoder.matches(request.password(), admin.passwordHash())) {
            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }
        String token = tokenProvider.createAdminToken(admin.id(), admin.email());
        return LoginResponse.of(token, tokenProvider.getAccessExpiresInSeconds(), admin.name());
    }
}
