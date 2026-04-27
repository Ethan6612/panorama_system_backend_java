package com.panorama.config;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * 执法任务状态枚举转换器
 */
@Converter(autoApply = true)
public class TaskStatusConverter implements AttributeConverter<com.panorama.entity.LawEnforcementTask.Status, String> {
    
    @Override
    public String convertToDatabaseColumn(com.panorama.entity.LawEnforcementTask.Status status) {
        if (status == null) {
            return null;
        }
        return status.name().toLowerCase();
    }
    
    @Override
    public com.panorama.entity.LawEnforcementTask.Status convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }
        try {
            return com.panorama.entity.LawEnforcementTask.Status.valueOf(dbData.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("未知的任务状态: " + dbData);
        }
    }
}
