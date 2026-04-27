package com.panorama.config;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * 执法任务优先级枚举转换器
 */
@Converter(autoApply = true)
public class TaskPriorityConverter implements AttributeConverter<com.panorama.entity.LawEnforcementTask.Priority, String> {
    
    @Override
    public String convertToDatabaseColumn(com.panorama.entity.LawEnforcementTask.Priority priority) {
        if (priority == null) {
            return null;
        }
        return priority.name().toLowerCase();
    }
    
    @Override
    public com.panorama.entity.LawEnforcementTask.Priority convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }
        try {
            return com.panorama.entity.LawEnforcementTask.Priority.valueOf(dbData.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("未知的任务优先级: " + dbData);
        }
    }
}
