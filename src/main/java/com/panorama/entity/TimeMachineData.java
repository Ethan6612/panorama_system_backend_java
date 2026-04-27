package com.panorama.entity;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "time_machine_data")
public class TimeMachineData {
    @Id
    @Column(name = "time_machine_id", length = 50)
    private String timeMachineId;

    @Column(name = "location_id", nullable = false)
    private Integer locationId;

    @Column(name = "panorama_id", nullable = false)
    private Integer panoramaId;

    @Column(nullable = false)
    private Integer year;

    @Column(nullable = false)
    private Integer month;

    @Column(nullable = false, length = 100)
    private String label;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String address;

    @Column(name = "image_ids", columnDefinition = "JSON")
    private String imageIds;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Transient
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public List<Integer> getImageIdsList() {
        if (imageIds == null || imageIds.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(imageIds, new TypeReference<List<Integer>>() {});
        } catch (IOException e) {
            return null;
        }
    }

    public void setImageIdsList(List<Integer> ids) {
        try {
            this.imageIds = objectMapper.writeValueAsString(ids);
        } catch (IOException e) {
            this.imageIds = null;
        }
    }
}
