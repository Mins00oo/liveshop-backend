package com.happysuju.domain.admin.controller;

import com.happysuju.domain.admin.dto.LoginRequest;
import com.happysuju.domain.admin.dto.LoginResponse;
import com.happysuju.domain.admin.service.AdminAuthService;
import com.happysuju.global.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 관리자 인증 컨트롤러. 전역 프리픽스가 붙어 실제 경로는 POST /api/v1/admin/auth/login (공개).
 */
@Tag(name = "Admin Auth", description = "관리자 로그인/토큰")
@RestController
@RequestMapping("/admin/auth")
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    public AdminAuthController(AdminAuthService adminAuthService) {
        this.adminAuthService = adminAuthService;
    }

    @Operation(summary = "관리자 로그인", description = "이메일/비밀번호로 로그인하고 JWT 액세스 토큰을 발급 (공개)")
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(adminAuthService.login(request));
    }
}
