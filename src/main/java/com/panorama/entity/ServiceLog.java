package com.panorama.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "service_logs")
public class ServiceLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id")
    private Integer logId;

    @Column(name = "service_name", nullable = false, length = 100)
    private String serviceName;

    @Column
    private LocalDateTime timestamp;

    @Column(length = 20)
    private String level = "INFO";

    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;

    @Column(length = 100)
    private String source;

    @Column(name = "metadata", columnDefinition = "JSON")
    private String metadata;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
