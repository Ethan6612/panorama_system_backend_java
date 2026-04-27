package com.panorama.controller;

import com.panorama.common.BaseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/system")
@RequiredArgsConstructor
public class SystemController {
    
    /**
     * 系统健康检查
     */
    @GetMapping("/health")
    public BaseResponse<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "healthy");
        health.put("timestamp", LocalDateTime.now().toString());
        health.put("version", "1.0.0");
        health.put("uptime", "99.9%");
        
        return BaseResponse.success(health);
    }
    
    /**
     * 获取系统信息
     */
    @GetMapping("/info")
    public BaseResponse<Map<String, Object>> getSystemInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("application", "全景系统管理平台");
        info.put("version", "1.0.0");
        info.put("framework", "Spring Boot 3.2.0");
        info.put("java_version", System.getProperty("java.version"));
        info.put("os_name", System.getProperty("os.name"));
        
        return BaseResponse.success(info);
    }
}
