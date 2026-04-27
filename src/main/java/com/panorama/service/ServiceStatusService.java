package com.panorama.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ServiceStatusService {
    
    public List<Map<String, Object>> getServiceStatusList() {
        List<Map<String, Object>> services = new ArrayList<>();
        
        // 模拟服务状态数据（增强版，符合前端需求）
        Map<String, Object> apiService = new HashMap<>();
        apiService.put("name", "Web服务器");
        apiService.put("status", "running");
        apiService.put("pid", 12345);
        apiService.put("cpu", 15.2);
        long memory1 = 256L * 1024 * 1024; // 256MB in bytes
        apiService.put("memory", memory1);
        apiService.put("memory_text", formatMemory(memory1));
        apiService.put("uptime", "7天3小时");
        apiService.put("lastCheck", java.time.LocalDateTime.now().toString());
        apiService.put("description", "处理HTTP请求的主Web服务");
        services.add(apiService);
        
        Map<String, Object> dbService = new HashMap<>();
        dbService.put("name", "数据库服务");
        dbService.put("status", "running");
        dbService.put("pid", 12346);
        dbService.put("cpu", 32.1);
        long memory2 = 1024L * 1024 * 1024; // 1GB in bytes
        dbService.put("memory", memory2);
        dbService.put("memory_text", formatMemory(memory2));
        dbService.put("uptime", "15天2小时");
        dbService.put("lastCheck", java.time.LocalDateTime.now().toString());
        dbService.put("description", "MySQL数据库服务，存储系统数据");
        services.add(dbService);
        
        Map<String, Object> cacheService = new HashMap<>();
        cacheService.put("name", "缓存服务");
        cacheService.put("status", "warning");
        cacheService.put("pid", 12347);
        cacheService.put("cpu", 85.3);
        long memory3 = 512L * 1024 * 1024; // 512MB in bytes
        cacheService.put("memory", memory3);
        cacheService.put("memory_text", formatMemory(memory3));
        cacheService.put("uptime", "3天8小时");
        cacheService.put("lastCheck", java.time.LocalDateTime.now().toString());
        cacheService.put("description", "Redis缓存服务，提高查询性能");
        services.add(cacheService);
        
        return services;
    }
    
    /**
     * 格式化内存大小为易读的字符串
     */
    private String formatMemory(long bytesSize) {
        if (bytesSize == 0) return "0 B";
        String[] units = {"B", "KB", "MB", "GB", "TB"};
        double size = bytesSize;
        int unitIndex = 0;
        while (size >= 1024 && unitIndex < units.length - 1) {
            size /= 1024;
            unitIndex++;
        }
        if (unitIndex == 0) {
            return (int) size + " " + units[unitIndex];
        } else {
            return String.format("%.1f %s", size, units[unitIndex]);
        }
    }
    
    public Map<String, Object> getSystemAlerts() {
        Map<String, Object> alerts = new HashMap<>();
        alerts.put("total_alerts", 0);
        alerts.put("critical", 0);
        alerts.put("warning", 0);
        alerts.put("info", 0);
        alerts.put("alerts_list", new ArrayList<>());
        
        return alerts;
    }
    
    public Map<String, Object> getMonitorConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("collection_interval", 60); // 秒
        config.put("retention_days", 30);
        config.put("cpu_threshold", 80.0);
        config.put("memory_threshold", 85.0);
        config.put("disk_threshold", 90.0);
        config.put("enabled", true);
        
        return config;
    }
    
    public void updateMonitorConfig(Map<String, Object> newConfig) {
        // TODO: 实现配置更新逻辑
        // 这里可以保存到数据库或配置文件
    }
    
    /**
     * 获取指定服务的运行日志
     */
    public List<Map<String, Object>> getServiceLogs(String serviceName, int limit, String level) {
        List<Map<String, Object>> logs = new ArrayList<>();
        
        // 模拟服务日志数据
        String[] levels = {"INFO", "WARN", "ERROR"};
        String[] messages;
        
        if ("web_server".equals(serviceName)) {
            messages = new String[]{
                "Web服务器启动完成",
                "监听端口: 8080",
                "收到来自192.168.1.100的请求",
                "数据库连接池初始化完成",
                "API请求处理平均时间: 120ms"
            };
        } else {
            messages = new String[]{
                "服务启动成功",
                "正在初始化...",
                "检测到配置变更",
                "连接到数据库",
                "内存使用率正常"
            };
        }
        
        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < Math.min(limit, 20); i++) {
            Map<String, Object> log = new HashMap<>();
            log.put("time", now.minusMinutes(i * 5L).toString());
            log.put("level", levels[i % 3]);
            log.put("message", messages[i % messages.length] + " (" + i + ")");
            log.put("source", serviceName);
            logs.add(log);
        }
        
        // 如果指定了级别过滤
        if (level != null && !level.isEmpty()) {
            String finalLevel = level.toUpperCase();
            logs.removeIf(log -> !finalLevel.equals(log.get("level")));
        }
        
        return logs;
    }
}
