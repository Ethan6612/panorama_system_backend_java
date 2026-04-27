package com.panorama.service;

import com.panorama.entity.Panorama;
import com.panorama.entity.SystemPerformance;
import com.panorama.entity.User;
import com.panorama.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {
    
    private final UserRepository userRepository;
    private final LocationRepository locationRepository;
    private final PanoramaRepository panoramaRepository;
    private final ShopRepository shopRepository;
    private final LawEnforcementTaskRepository taskRepository;
    private final OperationLogRepository operationLogRepository;
    private final SystemPerformanceRepository systemPerformanceRepository;
    
    public Map<String, Object> getAdminDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 全景图统计 - 按照 Python 版本实现
        long totalPanoramas = panoramaRepository.count();
        stats.put("totalPanoramas", totalPanoramas);
        
        // 待审核数量
        long pendingReview = panoramaRepository.findByStatusOrderByCreatedAtDesc(Panorama.Status.PENDING).size();
        stats.put("pendingReview", pendingReview);
        
        // 本周新增
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
        long weeklyNew = panoramaRepository.findAll().stream()
            .filter(p -> p.getCreatedAt() != null && p.getCreatedAt().isAfter(weekAgo))
            .count();
        stats.put("weeklyNew", weeklyNew);
        
        // 在线用户数（最近5分钟登录的用户）
        LocalDateTime fiveMinutesAgo = LocalDateTime.now().minusMinutes(5);
        long onlineUsers = userRepository.findAll().stream()
            .filter(u -> u.getLastLoginTime() != null && u.getLastLoginTime().isAfter(fiveMinutesAgo))
            .count();
        stats.put("onlineUsers", onlineUsers);
        
        // 今日活跃用户
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        long todayActiveUsers = userRepository.findAll().stream()
            .filter(u -> u.getLastLoginTime() != null && !u.getLastLoginTime().isBefore(todayStart))
            .count();
        stats.put("todayActiveUsers", todayActiveUsers);
        
        // 地点统计
        long locationsWithPanorama = locationRepository.findAll().stream()
            .filter(loc -> loc.getPanoramaId() != null)
            .count();
        long totalLocations = locationRepository.count();
        stats.put("locationsWithPanorama", locationsWithPanorama);
        stats.put("totalLocations", totalLocations);
        
        // 系统健康状态
        Map<String, Object> systemHealth = getSystemHealth();
        stats.put("systemHealth", systemHealth);
        
        return stats;
    }
    
    /**
     * 获取系统健康状态
     */
    private Map<String, Object> getSystemHealth() {
        Map<String, Object> health = new HashMap<>();
        
        // 尝试从数据库获取最新的性能数据
        List<SystemPerformance> performances = systemPerformanceRepository.findAll();
        if (!performances.isEmpty()) {
            // 获取最新的一条记录
            SystemPerformance latest = performances.stream()
                .max((p1, p2) -> p1.getTimestamp().compareTo(p2.getTimestamp()))
                .orElse(null);
            
            if (latest != null) {
                health.put("cpu", latest.getCpuUsage());
                health.put("memory", latest.getMemoryUsage());
                health.put("disk", latest.getDiskUsage());
                return health;
            }
        }
        
        // 如果没有性能数据，返回默认值
        health.put("cpu", 0.0);
        health.put("memory", 0.0);
        health.put("disk", 0.0);
        return health;
    }
    
    public Map<String, Object> getDetailedAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        
        // 用户增长趋势(最近7天)
        List<Map<String, Object>> userGrowth = new java.util.ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            java.time.LocalDate date = java.time.LocalDate.now().minusDays(i);
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date.toString());
            dayData.put("count", 0); // TODO: 实现实际统计
            userGrowth.add(dayData);
        }
        analytics.put("user_growth", userGrowth);
        
        // 地点分布统计
        Map<String, Long> locationDistribution = new HashMap<>();
        locationDistribution.put("verified", 0L);
        locationDistribution.put("unverified", 0L);
        analytics.put("location_distribution", locationDistribution);
        
        // 全景图状态分布
        Map<String, Long> panoramaStatus = new HashMap<>();
        panoramaStatus.put("published", 0L);
        panoramaStatus.put("pending", 0L);
        panoramaStatus.put("draft", 0L);
        analytics.put("panorama_status", panoramaStatus);
        
        // 商铺类型分布
        Map<String, Long> shopTypes = new HashMap<>();
        shopTypes.put("restaurant", shopRepository.findAll().stream()
            .filter(s -> s.getRole() == com.panorama.entity.Shop.UserRole.ADMIN).count());
        shopTypes.put("supermarket", shopRepository.findAll().stream()
            .filter(s -> s.getRole() == com.panorama.entity.Shop.UserRole.ADVANCED).count());
        shopTypes.put("hotel", shopRepository.findAll().stream()
            .filter(s -> s.getRole() == com.panorama.entity.Shop.UserRole.USER).count());
        analytics.put("shop_types", shopTypes);
        
        // 任务完成情况
        Map<String, Object> taskCompletion = new HashMap<>();
        long totalTasks = taskRepository.count();
        long completedTasks = taskRepository.findAll().stream()
            .filter(t -> "completed".equals(t.getStatus())).count();
        taskCompletion.put("total", totalTasks);
        taskCompletion.put("completed", completedTasks);
        taskCompletion.put("completion_rate", totalTasks > 0 ? 
            String.format("%.1f%%", (double) completedTasks / totalTasks * 100) : "0%");
        analytics.put("task_completion", taskCompletion);
        
        return analytics;
    }
}
