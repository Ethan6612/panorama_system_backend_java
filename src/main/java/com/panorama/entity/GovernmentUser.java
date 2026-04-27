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
@Table(name = "government_users")
public class GovernmentUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "gov_user_id")
    private Integer govUserId;

    @Column(unique = true, nullable = false, length = 50)
    private String username;

    @Column(nullable = false, length = 255)
    private String password;

    @Column(unique = true, nullable = false, length = 100)
    private String email;

    @Column(length = 20)
    private String phone;

    @Column(nullable = false, length = 100)
    private String department;

    @Column(length = 100)
    private String position;

    @Column(columnDefinition = "JSON")
    private String permissions;

    // 使用自定义转换器自动处理大小写转换
    @Column(columnDefinition = "ENUM('admin', 'supervisor', 'officer') DEFAULT 'officer'")
    private Role role = Role.OFFICER;

    @Column(columnDefinition = "BOOLEAN DEFAULT TRUE")
    private Boolean status = true;

    @Column(name = "last_login_time")
    private LocalDateTime lastLoginTime;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum Role {
        ADMIN, SUPERVISOR, OFFICER
    }

    @Transient
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public Map<String, Object> getPermissionsMap() {
        if (permissions == null || permissions.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(permissions, new TypeReference<Map<String, Object>>() {});
        } catch (IOException e) {
            return null;
        }
    }

    public void setPermissionsMap(Map<String, Object> permissionsMap) {
        try {
            this.permissions = objectMapper.writeValueAsString(permissionsMap);
        } catch (IOException e) {
            this.permissions = null;
        }
    }
}
