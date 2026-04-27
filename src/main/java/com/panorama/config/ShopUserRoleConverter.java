package com.panorama.config;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * 商铺用户角色枚举转换器
 */
@Converter(autoApply = true)
public class ShopUserRoleConverter implements AttributeConverter<com.panorama.entity.Shop.UserRole, String> {
    
    @Override
    public String convertToDatabaseColumn(com.panorama.entity.Shop.UserRole role) {
        if (role == null) {
            return null;
        }
        return role.name().toLowerCase();
    }
    
    @Override
    public com.panorama.entity.Shop.UserRole convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }
        try {
            return com.panorama.entity.Shop.UserRole.valueOf(dbData.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("未知的商铺用户角色: " + dbData);
        }
    }
}
