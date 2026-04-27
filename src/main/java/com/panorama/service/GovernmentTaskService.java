package com.panorama.service;

import com.panorama.entity.LawEnforcementTask;
import com.panorama.entity.Panorama;
import com.panorama.entity.Location;
import com.panorama.repository.LawEnforcementTaskRepository;
import com.panorama.repository.PanoramaRepository;
import com.panorama.repository.LocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GovernmentTaskService {
    
    private final LawEnforcementTaskRepository taskRepository;
    private final PanoramaRepository panoramaRepository;
    private final LocationRepository locationRepository;
    
    public Map<String, Object> getTaskDetail(Integer taskId) {
        LawEnforcementTask task = taskRepository.findById(taskId)
            .orElseThrow(() -> new RuntimeException("任务不存在"));
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", task.getTaskId());
        result.put("title", task.getTitle());
        result.put("description", task.getDescription());
        result.put("status", task.getStatus().name().toLowerCase());
        result.put("task_type", task.getTaskType());
        result.put("priority", task.getPriority().name().toLowerCase());
        result.put("longitude", task.getLongitude());
        result.put("latitude", task.getLatitude());
        result.put("address", task.getAddress());
        result.put("assigned_to", task.getAssignedTo());
        result.put("created_by", task.getCreatedBy());
        result.put("due_date", null); // TODO: 添加dueDate字段
        result.put("completed_at", null); // TODO: 添加completedAt字段
        result.put("created_at", task.getCreatedAt() != null ? 
            task.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
        
        return result;
    }
    
    @Transactional
    public void updateTask(Integer taskId, Map<String, Object> updateData, Integer userId) {
        LawEnforcementTask task = taskRepository.findById(taskId)
            .orElseThrow(() -> new RuntimeException("任务不存在"));
        
        if (updateData.containsKey("title")) {
            task.setTitle((String) updateData.get("title"));
        }
        if (updateData.containsKey("description")) {
            task.setDescription((String) updateData.get("description"));
        }
        if (updateData.containsKey("status")) {
            String statusStr = (String) updateData.get("status");
            try {
                task.setStatus(LawEnforcementTask.Status.valueOf(statusStr.toUpperCase()));
            } catch (Exception e) {
                throw new RuntimeException("无效的任务状态: " + statusStr);
            }
        }
        if (updateData.containsKey("task_type")) {
            task.setTaskType((String) updateData.get("task_type"));
        }
        if (updateData.containsKey("priority")) {
            String priorityStr = (String) updateData.get("priority");
            try {
                task.setPriority(LawEnforcementTask.Priority.valueOf(priorityStr.toUpperCase()));
            } catch (Exception e) {
                throw new RuntimeException("无效的优先级: " + priorityStr);
            }
        }
        if (updateData.containsKey("assigned_to")) {
            task.setAssignedTo((Integer) updateData.get("assigned_to"));
        }
        // TODO: 添加dueDate字段支持
        
        taskRepository.save(task);
    }
    
    /**
     * 获取政府端所有全景数据
     */
    public List<Map<String, Object>> getAllPanoramasGov(Integer zoomLevel, String bounds) {
        // 获取已发布的全景图
        List<Panorama> panoramas = panoramaRepository.findAll().stream()
            .filter(p -> "published".equals(p.getStatus().name().toLowerCase()))
            .collect(Collectors.toList());
        
        return panoramas.stream().map(panorama -> {
            Map<String, Object> panoramaMap = new HashMap<>();
            panoramaMap.put("id", panorama.getPanoramaId());
            panoramaMap.put("panorama_image", "/api/images/" + panorama.getPanoramaImageId());
            panoramaMap.put("thumbnail", "/api/images/" + panorama.getThumbnailImageId());
            panoramaMap.put("description", panorama.getDescription());
            panoramaMap.put("shoot_time", panorama.getShootTime() != null ? 
                panorama.getShootTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
            panoramaMap.put("longitude", panorama.getLongitude());
            panoramaMap.put("latitude", panorama.getLatitude());
            panoramaMap.put("status", panorama.getStatus().name().toLowerCase());
            
            // 查找关联的地点
            Optional<Location> locationOpt = locationRepository.findAll().stream()
                .filter(loc -> loc.getPanoramaId() != null && loc.getPanoramaId().equals(panorama.getPanoramaId()))
                .findFirst();
            
            if (locationOpt.isPresent()) {
                Location location = locationOpt.get();
                Map<String, Object> locationInfo = new HashMap<>();
                locationInfo.put("id", location.getLocationId());
                locationInfo.put("name", location.getName());
                locationInfo.put("address", location.getAddress());
                panoramaMap.put("location_info", locationInfo);
                panoramaMap.put("is_used", true);
            } else {
                panoramaMap.put("location_info", null);
                panoramaMap.put("is_used", false);
            }
            
            // 元数据
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("camera", "DJI Mavic 3");
            metadata.put("resolution", "8192x4096");
            panoramaMap.put("metadata", metadata);
            
            return panoramaMap;
        }).collect(Collectors.toList());
    }
}
