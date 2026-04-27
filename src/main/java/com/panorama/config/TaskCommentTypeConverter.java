package com.panorama.config;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * 任务评论类型枚举转换器
 */
@Converter(autoApply = true)
public class TaskCommentTypeConverter implements AttributeConverter<com.panorama.entity.TaskComment.CommentType, String> {
    
    @Override
    public String convertToDatabaseColumn(com.panorama.entity.TaskComment.CommentType commentType) {
        if (commentType == null) {
            return null;
        }
        return commentType.name().toLowerCase();
    }
    
    @Override
    public com.panorama.entity.TaskComment.CommentType convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }
        try {
            return com.panorama.entity.TaskComment.CommentType.valueOf(dbData.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("未知的评论类型: " + dbData);
        }
    }
}
