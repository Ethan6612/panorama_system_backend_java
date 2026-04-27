package com.panorama.entity;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Entity
@Table(name = "panoramas")
public class Panorama {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "panorama_id")
    private Integer panoramaId;

    @Column(name = "panorama_image_id", nullable = false)
    private Integer panoramaImageId;

    @Column(name = "thumbnail_image_id", nullable = false)
    private Integer thumbnailImageId;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "shoot_time", nullable = false)
    private LocalDateTime shootTime;

    private Float longitude;
    private Float latitude;

    // 使用自定义转换器自动处理大小写转换（PanoramaStatusConverter）
    @Column(columnDefinition = "ENUM('pending', 'published', 'rejected') DEFAULT 'pending'")
    private Status status = Status.PENDING;

    @Column(name = "image_metadata", columnDefinition = "JSON")
    private String imageMetadata;

    @Column(name = "created_by")
    private Integer createdBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum Status {
        PENDING, PUBLISHED, REJECTED
    }

    @Transient
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public Map<String, Object> getImageMetadataMap() {
        if (imageMetadata == null || imageMetadata.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(imageMetadata, new TypeReference<Map<String, Object>>() {});
        } catch (IOException e) {
            return null;
        }
    }

    public void setImageMetadataMap(Map<String, Object> metadata) {
        try {
            this.imageMetadata = objectMapper.writeValueAsString(metadata);
        } catch (IOException e) {
            this.imageMetadata = null;
        }
    }
}
