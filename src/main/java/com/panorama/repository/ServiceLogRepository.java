package com.panorama.repository;

import com.panorama.entity.ServiceLog;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceLogRepository extends JpaRepository<ServiceLog, Integer> {
    List<ServiceLog> findByServiceNameOrderByTimestampDesc(String serviceName, Pageable pageable);
    List<ServiceLog> findByServiceNameAndLevelOrderByTimestampDesc(String serviceName, String level, Pageable pageable);
}
