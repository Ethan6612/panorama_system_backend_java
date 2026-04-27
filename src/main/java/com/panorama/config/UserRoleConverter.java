package com.panorama.config;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * 用户角色枚举转换器
 * 将数据库中的小写字符串转换为Java枚举的大写形式
 */
@Converter(autoApply = true)
public class UserRoleConverter implements AttributeConverter<com.panorama.entity.User.Role, String> {
    
    @Override
    public String convertToDatabaseColumn(com.panorama.entity.User.Role role) {
        if (role == null) {
            return null;
        }
        // 将枚举名称转换为小写存储到数据库
        return role.name().toLowerCase();
    }
    
    @Override
    public com.panorama.entity.User.Role convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }
        try {
            // 将数据库中的小写字符串转换为大写，再匹配枚举
            return com.panorama.entity.User.Role.valueOf(dbData.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("未知的用户角色: " + dbData);
        }
    }
}
