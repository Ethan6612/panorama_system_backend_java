package com.panorama.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "system_performance")
public class SystemPerformance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column
    private LocalDateTime timestamp;

    @Column(name = "cpu_usage", columnDefinition = "FLOAT DEFAULT 0.0")
    private Float cpuUsage = 0.0f;

    @Column(name = "memory_usage", columnDefinition = "FLOAT DEFAULT 0.0")
    private Float memoryUsage = 0.0f;

    @Column(name = "disk_usage", columnDefinition = "FLOAT DEFAULT 0.0")
    private Float diskUsage = 0.0f;

    @Column(name = "disk_iops", columnDefinition = "INTEGER DEFAULT 0")
    private Integer diskIops = 0;

    @Column(name = "network_upload", columnDefinition = "FLOAT DEFAULT 0.0")
    private Float networkUpload = 0.0f;

    @Column(name = "network_download", columnDefinition = "FLOAT DEFAULT 0.0")
    private Float networkDownload = 0.0f;

    @Column(name = "api_response_time", columnDefinition = "FLOAT DEFAULT 0.0")
    private Float apiResponseTime = 0.0f;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
