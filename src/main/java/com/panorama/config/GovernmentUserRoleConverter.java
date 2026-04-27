package com.panorama.config;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * 政府用户角色枚举转换器
 */
@Converter(autoApply = true)
public class GovernmentUserRoleConverter implements AttributeConverter<com.panorama.entity.GovernmentUser.Role, String> {
    
    @Override
    public String convertToDatabaseColumn(com.panorama.entity.GovernmentUser.Role role) {
        if (role == null) {
            return null;
        }
        return role.name().toLowerCase();
    }
    
    @Override
    public com.panorama.entity.GovernmentUser.Role convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }
        try {
            return com.panorama.entity.GovernmentUser.Role.valueOf(dbData.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("未知的政府用户角色: " + dbData);
        }
    }
}
