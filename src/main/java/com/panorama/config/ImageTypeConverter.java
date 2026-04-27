package com.panorama.config;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * 图片类型枚举转换器
 */
@Converter(autoApply = true)
public class ImageTypeConverter implements AttributeConverter<com.panorama.entity.ImageStorage.ImageType, String> {
    
    @Override
    public String convertToDatabaseColumn(com.panorama.entity.ImageStorage.ImageType imageType) {
        if (imageType == null) {
            return null;
        }
        return imageType.name().toLowerCase();
    }
    
    @Override
    public com.panorama.entity.ImageStorage.ImageType convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }
        try {
            return com.panorama.entity.ImageStorage.ImageType.valueOf(dbData.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("未知的图片类型: " + dbData);
        }
    }
}
