package com.panorama.service;

import com.panorama.entity.OperationLog;
import com.panorama.repository.OperationLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OperationLogQueryService {
    
    private final OperationLogRepository operationLogRepository;
    
    public List<Map<String, Object>> getOperationLogs(
            String operator, String actionType, 
            LocalDateTime startTime, LocalDateTime endTime,
            int page, int pageSize) {
        
        // 获取总数（用于分页）
        long total = operationLogRepository.count();
        
        List<OperationLog> logs = operationLogRepository.findAll().stream()
            .filter(log -> operator == null || operator.isEmpty() || log.getOperator().contains(operator))
            .filter(log -> actionType == null || actionType.isEmpty() || actionType.equals(log.getAction()))
            .filter(log -> startTime == null || (log.getOperationTime() != null && !log.getOperationTime().isBefore(startTime)))
            .filter(log -> endTime == null || (log.getOperationTime() != null && !log.getOperationTime().isAfter(endTime)))
            .sorted((l1, l2) -> {
                if (l1.getOperationTime() == null) return 1;
                if (l2.getOperationTime() == null) return -1;
                return l2.getOperationTime().compareTo(l1.getOperationTime());
            })
            .skip((long) (page - 1) * pageSize)
            .limit(pageSize)
            .collect(Collectors.toList());
        
        return logs.stream().map(log -> {
            Map<String, Object> logMap = new HashMap<>();
            logMap.put("id", log.getLogId());
            logMap.put("operator", log.getOperator());
            logMap.put("action", log.getAction());
            logMap.put("target", log.getTarget());
            logMap.put("time", log.getOperationTime() != null ? 
                log.getOperationTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
            logMap.put("ip", log.getIpAddress());
            logMap.put("result", log.getResult() != null ? log.getResult().toString() : "失败");
            return logMap;
        }).collect(Collectors.toList());
    }
}
