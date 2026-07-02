package com.happysuju.domain.admin.dto;

import java.time.OffsetDateTime;

/**
 * admin_user 테이블 매핑 도메인 객체.
 * map-underscore-to-camel-case 로 password_hash → passwordHash 매핑.
 */
public record AdminUser(
        Long id,
        String email,
        String passwordHash,
        String name,
        OffsetDateTime createdAt
) {
}
