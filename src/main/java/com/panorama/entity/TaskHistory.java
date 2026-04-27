package com.panorama.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "task_history")
public class TaskHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "history_id")
    private Integer historyId;

    @Column(name = "task_id", nullable = false)
    private Integer taskId;

    @Column(nullable = false, length = 100)
    private String action;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @Column(name = "performed_by", nullable = false)
    private Integer performedBy;

    @CreationTimestamp
    @Column(name = "performed_at", updatable = false)
    private LocalDateTime performedAt;

    @Column(name = "old_status", length = 50)
    private String oldStatus;

    @Column(name = "new_status", length = 50)
    private String newStatus;

    @Column(name = "history_metadata", columnDefinition = "JSON")
    private String historyMetadata;
}
