package com.panorama.repository;

import com.panorama.entity.TaskComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskCommentRepository extends JpaRepository<TaskComment, Integer> {
    List<TaskComment> findByTaskIdOrderByCreatedAtDesc(Integer taskId);
    List<TaskComment> findByTaskIdOrderByCreatedAtAsc(Integer taskId);
}
