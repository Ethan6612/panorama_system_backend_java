package com.panorama.service;

import com.panorama.entity.SystemPerformance;
import com.panorama.repository.SystemPerformanceRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PerformanceMonitorService {
    
    private final SystemPerformanceRepository performanceRepository;
    
    private ScheduledExecutorService scheduler;
    
    /**
     * 应用启动时初始化
     */
    @PostConstruct
    public void init() {
        // 启动时检查是否需要生成初始数据
        generateInitialDataIfNeeded();
        
        // 启动时清理旧数据
        cleanupOldData();
        
        // 启动后台定时任务，每60秒收集一次性能数据
        scheduler = Executors.newScheduledThreadPool(1);
        scheduler.scheduleAtFixedRate(this::collectPerformanceData, 60, 60, TimeUnit.SECONDS);
        
        // 每1小时清理一次旧数据（30天前）
        scheduler.scheduleAtFixedRate(this::cleanupOldData, 3600, 3600, TimeUnit.SECONDS);
        
        log.info("性能数据收集器已启动，每60秒收集一次数据，每1小时清理一次旧数据");
    }
    
    /**
     * 应用关闭时清理资源
     */
    @PreDestroy
    public void destroy() {
        if (scheduler != null) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
            }
            log.info("性能数据收集器已停止");
        }
    }
    
    /**
     * 收集性能数据
     */
    private void collectPerformanceData() {
        try {
            Map<String, Object> metrics = getSystemMetrics();
            
            SystemPerformance performance = new SystemPerformance();
            performance.setCpuUsage(((Double) metrics.get("cpu_usage")).floatValue());
            performance.setMemoryUsage(((Double) metrics.get("memory_usage")).floatValue());
            performance.setDiskUsage(((Double) metrics.get("disk_usage")).floatValue());
            performance.setDiskIops((Integer) metrics.get("disk_iops"));
            performance.setNetworkUpload(((Double) metrics.get("network_upload")).floatValue());
            performance.setNetworkDownload(((Double) metrics.get("network_download")).floatValue());
            performance.setApiResponseTime(((Double) metrics.get("api_response_time")).floatValue());
            performance.setTimestamp(LocalDateTime.now());
            
            performanceRepository.save(performance);
            
            log.info("性能数据已保存: CPU={}%, 内存={}%, 磁盘={}%", 
                metrics.get("cpu_usage"), metrics.get("memory_usage"), metrics.get("disk_usage"));
        } catch (Exception e) {
            log.error("保存性能数据失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 生成初始数据（如果数据库为空）
     */
    private void generateInitialDataIfNeeded() {
        long count = performanceRepository.count();
        if (count == 0) {
            log.info("数据库中没有性能数据，生成初始数据...");
            generateAndSaveInitialData();
        }
    }
    
    /**
     * 生成并保存初始性能数据
     */
    private void generateAndSaveInitialData() {
        List<SystemPerformance> performances = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        
        // 获取当前系统指标作为基础值
        Map<String, Object> currentMetrics = getSystemMetrics();
        double baseCpu = (Double) currentMetrics.getOrDefault("cpu_usage", 30.0);
        double baseMemory = (Double) currentMetrics.getOrDefault("memory_usage", 50.0);
        double baseDisk = (Double) currentMetrics.getOrDefault("disk_usage", 60.0);
        
        log.info("基于当前系统指标生成初始数据: CPU={}%, 内存={}%, 磁盘={}%", 
            baseCpu, baseMemory, baseDisk);
        
        // 生成最近1小时的数据，每分钟一个点，共60个
        for (int i = 0; i < 60; i++) {
            LocalDateTime timestamp = now.minusMinutes(59 - i);
            
            double cpu = Math.max(5, Math.min(95, baseCpu + Math.sin(i / 10.0) * 15 + (Math.random() * 10 - 5)));
            double memory = Math.max(20, Math.min(90, baseMemory + Math.cos(i / 8.0) * 10 + (Math.random() * 6 - 3)));
            double disk = Math.max(30, Math.min(95, baseDisk + Math.sin(i / 15.0) * 5 + (Math.random() * 4 - 2)));
            int diskIops = 100 + (int)(Math.random() * 700);
            double networkUpload = 0.1 + Math.random() * 4.9;
            double networkDownload = 1 + Math.random() * 14;
            double apiTime = Math.max(20, Math.min(500, 80 + Math.sin(i / 5.0) * 50 + (Math.random() * 20 - 10)));
            
            SystemPerformance performance = new SystemPerformance();
            performance.setCpuUsage((float) (Math.round(cpu * 10.0) / 10.0));
            performance.setMemoryUsage((float) (Math.round(memory * 10.0) / 10.0));
            performance.setDiskUsage((float) (Math.round(disk * 10.0) / 10.0));
            performance.setDiskIops(diskIops);
            performance.setNetworkUpload((float) (Math.round(networkUpload * 100.0) / 100.0));
            performance.setNetworkDownload((float) (Math.round(networkDownload * 100.0) / 100.0));
            performance.setApiResponseTime((float) Math.round(apiTime));
            performance.setTimestamp(timestamp);
            
            performances.add(performance);
        }
        
        performanceRepository.saveAll(performances);
        log.info("已生成并保存 {} 条初始性能数据", performances.size());
    }
    
    /**
     * 获取系统性能指标
     */
    private Map<String, Object> getSystemMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        
        // 模拟系统指标（未来可以接入真实的系统监控库如oshi）
        metrics.put("cpu_usage", 20.0 + Math.random() * 30);
        metrics.put("memory_usage", 40.0 + Math.random() * 30);
        metrics.put("disk_usage", 50.0 + Math.random() * 25);
        metrics.put("disk_iops", 100 + (int)(Math.random() * 400));
        metrics.put("network_upload", 0.1 + Math.random() * 2);
        metrics.put("network_download", 1.0 + Math.random() * 5);
        metrics.put("api_response_time", 50.0 + Math.random() * 100);
        
        return metrics;
    }
    
    /**
     * 清理30天前的旧数据
     */
    private void cleanupOldData() {
        try {
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(30);
            long countBefore = performanceRepository.count();
            
            // 使用JPA删除30天前的数据
            List<SystemPerformance> oldData = performanceRepository.findAll().stream()
                .filter(p -> p.getTimestamp() != null && p.getTimestamp().isBefore(cutoffDate))
                .collect(Collectors.toList());
            
            if (!oldData.isEmpty()) {
                performanceRepository.deleteAll(oldData);
                long countAfter = performanceRepository.count();
                log.info("已清理 {} 条旧性能数据（保留最近30天）", countBefore - countAfter);
            } else {
                log.debug("没有需要清理的旧数据（保留最近30天）");
            }
        } catch (Exception e) {
            log.error("清理旧性能数据失败: {}", e.getMessage(), e);
        }
    }
    
    public List<Map<String, Object>> getPerformanceData(String metricType, int hours) {
        LocalDateTime startTime = LocalDateTime.now().minusHours(hours);
        
        // 从数据库查询数据
        List<SystemPerformance> performances = performanceRepository.findAll().stream()
            .filter(p -> p.getTimestamp() != null && !p.getTimestamp().isBefore(startTime))
            .sorted((p1, p2) -> p1.getTimestamp().compareTo(p2.getTimestamp()))
            .collect(Collectors.toList());
        
        List<Map<String, Object>> result = performances.stream().map(perf -> {
            Map<String, Object> perfMap = new HashMap<>();
            String timeStr = perf.getTimestamp().format(
                java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            perfMap.put("time", timeStr);
            perfMap.put("timestamp", timeStr); // 兼容旧字段
            perfMap.put("cpu", perf.getCpuUsage());
            perfMap.put("memory", perf.getMemoryUsage());
            perfMap.put("disk", perf.getDiskUsage());
            perfMap.put("diskIOPS", perf.getDiskIops());
            perfMap.put("networkUpload", perf.getNetworkUpload());
            perfMap.put("networkDownload", perf.getNetworkDownload());
            perfMap.put("apiResponseTime", perf.getApiResponseTime());
            return perfMap;
        }).collect(Collectors.toList());
        
        // 添加实时数据到最后一个记录
        if (!result.isEmpty()) {
            try {
                SystemPerformance latest = performances.get(performances.size() - 1);
                SystemPerformance previous = performances.size() > 1 ? 
                    performances.get(performances.size() - 2) : null;
                
                Map<String, Object> realTime = new HashMap<>();
                realTime.put("cpuUsage", latest.getCpuUsage());
                realTime.put("cpuTrend", previous != null ? 
                    latest.getCpuUsage() - previous.getCpuUsage() : 0.0);
                realTime.put("memoryUsage", latest.getMemoryUsage());
                realTime.put("memoryTrend", previous != null ? 
                    latest.getMemoryUsage() - previous.getMemoryUsage() : 0.0);
                realTime.put("diskUsage", latest.getDiskUsage());
                realTime.put("diskTrend", previous != null ? 
                    latest.getDiskUsage() - previous.getDiskUsage() : 0.0);
                realTime.put("apiResponseTime", latest.getApiResponseTime());
                realTime.put("apiTrend", previous != null ? 
                    latest.getApiResponseTime() - previous.getApiResponseTime() : 0.0);
                
                result.get(result.size() - 1).put("realTime", realTime);
            } catch (Exception e) {
                log.warn("计算实时数据失败: {}", e.getMessage());
            }
        }
        
        return result;
    }
    
    /**
     * 获取系统详细信息
     */
    public Map<String, Object> getSystemInfo() {
        // TODO: 实现真实的系统信息获取，目前返回模拟数据
        Map<String, Object> systemInfo = new HashMap<>();
        
        // 系统基本信息
        Map<String, String> basicInfo = new HashMap<>();
        basicInfo.put("platform", System.getProperty("os.name"));
        basicInfo.put("platform_version", System.getProperty("os.version"));
        basicInfo.put("architecture", System.getProperty("os.arch"));
        basicInfo.put("java_version", System.getProperty("java.version"));
        basicInfo.put("hostname", "localhost");
        basicInfo.put("processor", "Intel Core i7-9700K @ 3.60GHz");
        systemInfo.put("system_info", basicInfo);
        
        // 性能指标（模拟）
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("cpu_usage", 35.5);
        metrics.put("memory_usage", 62.3);
        metrics.put("disk_usage", 45.8);
        metrics.put("disk_iops", 250);
        metrics.put("network_upload", 1.5);
        metrics.put("network_download", 3.2);
        metrics.put("api_response_time", 85.0);
        metrics.put("process_count", 150);
        metrics.put("uptime", "5天12小时30分钟");
        metrics.put("system_load", 2.35);
        systemInfo.put("metrics", metrics);
        
        // 内存详情（模拟）
        Map<String, Object> memory = new HashMap<>();
        memory.put("total", 16.0);
        memory.put("used", 9.9);
        memory.put("free", 6.1);
        memory.put("available", 8.5);
        memory.put("percent", 62.3);
        memory.put("swap_total", 8.0);
        memory.put("swap_used", 1.2);
        memory.put("swap_free", 6.8);
        memory.put("swap_percent", 15.0);
        systemInfo.put("memory", memory);
        
        // CPU信息（模拟）
        Map<String, Object> cpu = new HashMap<>();
        cpu.put("physical_cores", 8);
        cpu.put("total_cores", 8);
        cpu.put("cpu_freq", 3600.0);
        List<Double> cpuPerCore = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            cpuPerCore.add(20.0 + Math.random() * 30);
        }
        cpu.put("cpu_per_core", cpuPerCore);
        systemInfo.put("cpu", cpu);
        
        // 磁盘信息（模拟）
        List<Map<String, Object>> disks = new ArrayList<>();
        Map<String, Object> disk1 = new HashMap<>();
        disk1.put("device", "C:");
        disk1.put("mountpoint", "C:");
        disk1.put("fstype", "NTFS");
        disk1.put("total", 512.0);
        disk1.put("used", 250.5);
        disk1.put("free", 261.5);
        disk1.put("percent", 49);
        disks.add(disk1);
        systemInfo.put("disks", disks);
        
        // 网络信息（模拟）
        Map<String, Object> network = new HashMap<>();
        List<Map<String, Object>> interfaces = new ArrayList<>();
        Map<String, Object> iface1 = new HashMap<>();
        iface1.put("interface", "以太网");
        iface1.put("ip_address", "192.168.1.100");
        iface1.put("netmask", "255.255.255.0");
        iface1.put("broadcast", "192.168.1.255");
        interfaces.add(iface1);
        network.put("interfaces", interfaces);
        network.put("connections", 125);
        systemInfo.put("network", network);
        
        // 进程信息（模拟）
        List<Map<String, Object>> topProcesses = new ArrayList<>();
        String[] processNames = {"java.exe", "mysqld.exe", "redis-server.exe", "nginx.exe", "explorer.exe"};
        for (int i = 0; i < 5; i++) {
            Map<String, Object> process = new HashMap<>();
            process.put("pid", 12340 + i);
            process.put("name", processNames[i]);
            process.put("cpu_percent", 5.0 + Math.random() * 20);
            process.put("memory_percent", 2.0 + Math.random() * 15);
            process.put("status", "running");
            topProcesses.add(process);
        }
        systemInfo.put("top_processes", topProcesses);
        
        return systemInfo;
    }
}