package com.happysuju.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.HandlerTypePredicate;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 전역 API 프리픽스: com.happysuju.domain 하위 컨트롤러에 /api/v1 자동 부여.
 * (HealthController 도 com.happysuju.domain.health 이므로 /api/v1/health 로 매핑됨)
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.addPathPrefix("/api/v1",
                HandlerTypePredicate.forBasePackage("com.happysuju.domain"));
    }
}
