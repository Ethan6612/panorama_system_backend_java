package com.panorama.controller;

import com.panorama.common.BaseResponse;
import com.panorama.service.PerformanceMonitorService;
import com.panorama.service.ServiceStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/manager/monitor")
@RequiredArgsConstructor
public class PerformanceController {
    
    private final PerformanceMonitorService performanceMonitorService;
    private final ServiceStatusService serviceStatusService;
    
    /**
     * 获取性能监控数据
     */
    @GetMapping("/performance")
    public BaseResponse<List<Map<String, Object>>> getPerformanceData(
            @RequestParam(required = false) String timeRange,
            @RequestParam(required = false) String metric_type,
            @RequestParam(defaultValue = "24") int hours) {
        try {
            // 支持timeRange参数（前端使用）
            if (timeRange != null) {
                switch (timeRange) {
                    case "1h": hours = 1; break;
                    case "24h": hours = 24; break;
                    case "7d": hours = 168; break;
                    case "30d": hours = 720; break;
                }
            }
            List<Map<String, Object>> data = performanceMonitorService.getPerformanceData(metric_type, hours);
            return BaseResponse.success(data);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取性能数据失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取服务状态列表
     */
    @GetMapping("/services")
    public BaseResponse<List<Map<String, Object>>> getServiceStatus() {
        try {
            List<Map<String, Object>> services = serviceStatusService.getServiceStatusList();
            return BaseResponse.success(services);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取服务状态失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取系统告警信息
     */
    @GetMapping("/alerts")
    public BaseResponse<Map<String, Object>> getSystemAlerts() {
        try {
            Map<String, Object> alerts = serviceStatusService.getSystemAlerts();
            return BaseResponse.success(alerts);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取告警信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取监控配置
     */
    @GetMapping("/config")
    public BaseResponse<Map<String, Object>> getMonitorConfig() {
        try {
            Map<String, Object> config = serviceStatusService.getMonitorConfig();
            return BaseResponse.success(config);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取监控配置失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新监控配置
     */
    @PutMapping("/config")
    public BaseResponse<Void> updateMonitorConfig(@RequestBody Map<String, Object> newConfig) {
        try {
            serviceStatusService.updateMonitorConfig(newConfig);
            return BaseResponse.success("配置更新成功", null);
        } catch (Exception e) {
            return BaseResponse.error("500", "配置更新失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取系统详细信息
     */
    @GetMapping("/system/info")
    public BaseResponse<Map<String, Object>> getSystemInfo() {
        try {
            Map<String, Object> systemInfo = performanceMonitorService.getSystemInfo();
            return BaseResponse.success(systemInfo);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取系统信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取指定服务的运行日志
     */
    @GetMapping("/service-logs")
    public BaseResponse<List<Map<String, Object>>> getServiceLogs(
            @RequestParam String service_name,
            @RequestParam(defaultValue = "100") int limit,
            @RequestParam(required = false) String level) {
        try {
            List<Map<String, Object>> logs = serviceStatusService.getServiceLogs(service_name, limit, level);
            return BaseResponse.success(logs);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取服务日志失败: " + e.getMessage());
        }
    }
}
