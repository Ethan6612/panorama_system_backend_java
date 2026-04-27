package com.panorama.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "law_enforcement_tasks")
public class LawEnforcementTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "task_id")
    private Integer taskId;

    @Column(name = "task_code", unique = true, nullable = false, length = 50)
    private String taskCode;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @Column(name = "task_type", nullable = false, length = 50)
    private String taskType;

    // 使用自定义转换器自动处理大小写转换
    @Column(columnDefinition = "ENUM('low', 'medium', 'high', 'urgent') DEFAULT 'medium'")
    private Priority priority = Priority.MEDIUM;

    // 使用自定义转换器自动处理大小写转换
    @Column(columnDefinition = "ENUM('pending', 'assigned', 'in_progress', 'completed', 'cancelled') DEFAULT 'pending'")
    private Status status = Status.PENDING;

    @Column(nullable = false)
    private Float longitude;

    @Column(nullable = false)
    private Float latitude;

    @Column(columnDefinition = "TEXT")
    private String address;

    @Column(name = "assigned_to")
    private Integer assignedTo;

    @Column(name = "assigned_by")
    private Integer assignedBy;

    private LocalDateTime deadline;

    @Column(name = "completion_time")
    private LocalDateTime completionTime;

    @Column(columnDefinition = "JSON")
    private String attachments;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "created_by")
    private Integer createdBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum Priority {
        LOW, MEDIUM, HIGH, URGENT
    }

    public enum Status {
        PENDING, ASSIGNED, IN_PROGRESS, COMPLETED, CANCELLED
    }
}
