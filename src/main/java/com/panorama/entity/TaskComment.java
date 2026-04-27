package com.panorama.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "task_comments")
public class TaskComment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "comment_id")
    private Integer commentId;

    @Column(name = "task_id", nullable = false)
    private Integer taskId;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    // 使用自定义转换器自动处理大小写转换
    @Column(name = "comment_type", columnDefinition = "ENUM('comment', 'update', 'reminder') DEFAULT 'comment'")
    private CommentType commentType = CommentType.COMMENT;

    @Column(name = "created_by", nullable = false)
    private Integer createdBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(columnDefinition = "JSON")
    private String attachments;

    public enum CommentType {
        COMMENT, UPDATE, REMINDER
    }
}
