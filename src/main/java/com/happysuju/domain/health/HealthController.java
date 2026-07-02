package com.happysuju.domain.health;

import com.happysuju.global.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 공개 헬스 체크. 전역 프리픽스가 붙어 실제 경로는 GET /api/v1/health.
 */
@Tag(name = "Health", description = "서버 상태 확인")
@RestController
public class HealthController {

    @Operation(summary = "헬스 체크", description = "서버가 살아있는지 확인 (공개)")
    @GetMapping("/health")
    public ApiResponse<String> health() {
        return ApiResponse.ok("ok");
    }
}
