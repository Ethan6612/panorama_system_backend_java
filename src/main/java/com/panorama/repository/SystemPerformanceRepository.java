package com.panorama.repository;

import com.panorama.entity.SystemPerformance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SystemPerformanceRepository extends JpaRepository<SystemPerformance, Integer> {
    List<SystemPerformance> findByTimestampAfterOrderByTimestampAsc(LocalDateTime timestamp);
    SystemPerformance findFirstByOrderByTimestampDesc();
    void deleteByTimestampBefore(LocalDateTime timestamp);
}
