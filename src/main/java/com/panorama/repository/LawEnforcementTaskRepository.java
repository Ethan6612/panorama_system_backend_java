package com.panorama.repository;

import com.panorama.entity.LawEnforcementTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LawEnforcementTaskRepository extends JpaRepository<LawEnforcementTask, Integer> {
    Page<LawEnforcementTask> findByStatus(LawEnforcementTask.Status status, Pageable pageable);
    Page<LawEnforcementTask> findByTaskType(String taskType, Pageable pageable);
    Page<LawEnforcementTask> findByPriority(LawEnforcementTask.Priority priority, Pageable pageable);
    Page<LawEnforcementTask> findByAssignedTo(Integer assignedTo, Pageable pageable);
    
    @Query("SELECT t FROM LawEnforcementTask t WHERE t.createdAt >= :startDate")
    List<LawEnforcementTask> findByCreatedAtAfter(LocalDateTime startDate);
    
    boolean existsByTaskCode(String taskCode);
}
