package com.panorama.service;

import com.panorama.entity.OperationLog;
import com.panorama.repository.OperationLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OperationLogService {
    
    private final OperationLogRepository operationLogRepository;
    
    @Transactional
    public void logOperation(String operator, String action, String target, 
                            String ipAddress, OperationLog.Result result, String details) {
        OperationLog log = new OperationLog();
        log.setOperator(operator);
        log.setAction(action);
        log.setTarget(target);
        log.setOperationTime(LocalDateTime.now());
        log.setIpAddress(ipAddress);
        log.setResult(result);
        log.setDetails(details);
        
        operationLogRepository.save(log);
    }
}
