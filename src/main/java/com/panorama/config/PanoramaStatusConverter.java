package com.panorama.config;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * 全景图状态枚举转换器
 * 将数据库中的小写字符串转换为Java枚举的大写形式
 */
@Converter(autoApply = true)
public class PanoramaStatusConverter implements AttributeConverter<com.panorama.entity.Panorama.Status, String> {
    
    @Override
    public String convertToDatabaseColumn(com.panorama.entity.Panorama.Status status) {
        if (status == null) {
            return null;
        }
        // 将枚举名称转换为小写存储到数据库
        return status.name().toLowerCase();
    }
    
    @Override
    public com.panorama.entity.Panorama.Status convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }
        try {
            // 将数据库中的小写字符串转换为大写，再匹配枚举
            return com.panorama.entity.Panorama.Status.valueOf(dbData.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("未知的全景图状态: " + dbData);
        }
    }
}
