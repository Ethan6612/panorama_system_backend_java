package com.panorama.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "service_details")
public class ServiceDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "service_id")
    private Integer serviceId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "display_name", length = 100)
    private String displayName;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 20)
    private String status = "running";

    private Integer pid;

    @Column(name = "cpu_usage", columnDefinition = "FLOAT DEFAULT 0.0")
    private Float cpuUsage = 0.0f;

    @Column(name = "memory_usage", columnDefinition = "BIGINT DEFAULT 0")
    private Long memoryUsage = 0L;

    private String uptime;

    @Column(name = "last_check")
    private LocalDateTime lastCheck;

    private Integer port;

    @Column(name = "health_check_url", length = 255)
    private String healthCheckUrl;

    @Column(name = "auto_restart", columnDefinition = "BOOLEAN DEFAULT TRUE")
    private Boolean autoRestart = true;

    @Column(name = "max_retries", columnDefinition = "INTEGER DEFAULT 3")
    private Integer maxRetries = 3;

    @Column(name = "retry_count", columnDefinition = "INTEGER DEFAULT 0")
    private Integer retryCount = 0;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
