package com.happysuju.domain.admin.mapper;

import com.happysuju.domain.admin.dto.AdminUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * admin_user 매퍼. XML: resources/mapper/admin/AdminUserMapper.xml
 */
@Mapper
public interface AdminUserMapper {

    AdminUser findByEmail(@Param("email") String email);
}
