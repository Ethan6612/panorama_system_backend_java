package com.panorama.service;

import com.panorama.common.PageResult;
import com.panorama.entity.OperationLog;
import com.panorama.entity.Panorama;
import com.panorama.repository.LocationRepository;
import com.panorama.repository.OperationLogRepository;
import com.panorama.repository.PanoramaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PanoramaManagementService {
    
    private final PanoramaRepository panoramaRepository;
    private final LocationRepository locationRepository;
    private final OperationLogRepository operationLogRepository;
    
    public PageResult<Map<String, Object>> getDataList(String status, String keyword, int page, int pageSize) {
        Pageable pageable = PageRequest.of(page - 1, pageSize);
        Page<Panorama> panoramaPage;
        
        if ("all".equals(status)) {
            if (keyword != null && !keyword.isEmpty()) {
                panoramaPage = panoramaRepository.searchByKeyword(null, keyword, pageable);
            } else {
                panoramaPage = panoramaRepository.findAll(pageable);
            }
        } else {
            try {
                Panorama.Status statusEnum = Panorama.Status.valueOf(status.toUpperCase());
                panoramaPage = panoramaRepository.findByStatus(statusEnum, pageable);
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("无效的状态值: " + status);
            }
        }
        
        List<Map<String, Object>> dataList = panoramaPage.getContent().stream().map(panorama -> {
            Map<String, Object> dataMap = new HashMap<>();
            dataMap.put("id", panorama.getPanoramaId());
            dataMap.put("name", "全景图数据" + String.format("%03d", panorama.getPanoramaId()));
            dataMap.put("thumbnail", "/api/images/" + panorama.getThumbnailImageId());
            dataMap.put("shootTime", panorama.getShootTime());
            
            // 获取关联的地点
            locationRepository.findById(panorama.getPanoramaId()).ifPresentOrElse(
                location -> dataMap.put("location", location.getName()),
                () -> dataMap.put("location", "未使用")
            );
            
            dataMap.put("status", panorama.getStatus().name().toLowerCase());
            dataMap.put("statusText", getStatusText(panorama.getStatus()));
            
            return dataMap;
        }).collect(Collectors.toList());
        
        PageResult<Map<String, Object>> result = new PageResult<>();
        result.setList(dataList);
        result.setTotal(panoramaPage.getTotalElements());
        result.setPage(page);
        result.setPageSize(pageSize);
        
        return result;
    }
    
    @Transactional
    public void reviewData(Integer dataId, String action, String comment, String operator) {
        Panorama panorama = panoramaRepository.findById(dataId)
            .orElseThrow(() -> new RuntimeException("数据不存在"));
        
        Panorama.Status newStatus = "approve".equals(action) ? 
            Panorama.Status.PUBLISHED : Panorama.Status.REJECTED;
        
        panorama.setStatus(newStatus);
        panoramaRepository.save(panorama);
        
        // 记录操作日志
        OperationLog log = new OperationLog();
        log.setOperator(operator);
        log.setAction("数据审核");
        log.setTarget("全景图数据" + dataId);
        log.setOperationTime(java.time.LocalDateTime.now());
        log.setIpAddress("127.0.0.1");
        log.setResult(OperationLog.Result.成功);
        log.setDetails("审核操作: " + action + ", 备注: " + comment);
        operationLogRepository.save(log);
    }
    
    @Transactional
    public void deleteData(Integer dataId, String operator) {
        Panorama panorama = panoramaRepository.findById(dataId)
            .orElseThrow(() -> new RuntimeException("数据不存在"));
        
        // 解除地点关联
        locationRepository.findById(dataId).ifPresent(location -> {
            location.setPanoramaId(null);
            locationRepository.save(location);
        });
        
        panoramaRepository.delete(panorama);
        
        // 记录操作日志
        OperationLog log = new OperationLog();
        log.setOperator(operator);
        log.setAction("数据删除");
        log.setTarget("全景图数据" + dataId);
        log.setOperationTime(java.time.LocalDateTime.now());
        log.setIpAddress("127.0.0.1");
        log.setResult(OperationLog.Result.成功);
        log.setDetails("删除全景图数据及相关关联数据");
        operationLogRepository.save(log);
    }
    
    private String getStatusText(Panorama.Status status) {
        return switch (status) {
            case PENDING -> "待审核";
            case PUBLISHED -> "已发布";
            case REJECTED -> "已拒绝";
        };
    }
}
