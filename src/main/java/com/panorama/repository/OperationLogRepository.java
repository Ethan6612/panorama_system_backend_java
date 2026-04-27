package com.panorama.repository;

import com.panorama.entity.OperationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OperationLogRepository extends JpaRepository<OperationLog, Integer> {
    Page<OperationLog> findByOperatorContaining(String operator, Pageable pageable);
    Page<OperationLog> findByAction(String action, Pageable pageable);
    Page<OperationLog> findAllByOrderByOperationTimeDesc(Pageable pageable);
}
