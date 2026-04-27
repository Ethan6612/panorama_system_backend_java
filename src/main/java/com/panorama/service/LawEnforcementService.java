package com.panorama.service;

import com.panorama.common.PageResult;
import com.panorama.entity.GovernmentUser;
import com.panorama.entity.LawEnforcementTask;
import com.panorama.entity.TaskComment;
import com.panorama.entity.TaskHistory;
import com.panorama.repository.GovernmentUserRepository;
import com.panorama.repository.LawEnforcementTaskRepository;
import com.panorama.repository.TaskCommentRepository;
import com.panorama.repository.TaskHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LawEnforcementService {
    
    private final LawEnforcementTaskRepository taskRepository;
    private final TaskHistoryRepository historyRepository;
    private final TaskCommentRepository commentRepository;
    private final GovernmentUserRepository govUserRepository;
    
    public PageResult<Map<String, Object>> getTaskList(
            String status, String taskType, String priority,
            Integer assignedTo, int page, int pageSize) {
        
        Pageable pageable = PageRequest.of(page - 1, pageSize);
        Page<LawEnforcementTask> taskPage;
        
        if (status != null && !status.isEmpty()) {
            taskPage = taskRepository.findByStatus(LawEnforcementTask.Status.valueOf(status.toUpperCase()), pageable);
        } else if (taskType != null && !taskType.isEmpty()) {
            taskPage = taskRepository.findByTaskType(taskType, pageable);
        } else if (priority != null && !priority.isEmpty()) {
            taskPage = taskRepository.findByPriority(LawEnforcementTask.Priority.valueOf(priority.toUpperCase()), pageable);
        } else if (assignedTo != null) {
            taskPage = taskRepository.findByAssignedTo(assignedTo, pageable);
        } else {
            taskPage = taskRepository.findAll(pageable);
        }
        
        List<Map<String, Object>> taskList = taskPage.getContent().stream().map(task -> {
            Map<String, Object> taskMap = new HashMap<>();
            taskMap.put("id", task.getTaskId());
            taskMap.put("task_code", task.getTaskCode());
            taskMap.put("title", task.getTitle());
            taskMap.put("description", task.getDescription());
            taskMap.put("task_type", task.getTaskType());
            taskMap.put("priority", task.getPriority().name().toLowerCase());
            taskMap.put("status", task.getStatus().name().toLowerCase());
            taskMap.put("longitude", task.getLongitude());
            taskMap.put("latitude", task.getLatitude());
            taskMap.put("address", task.getAddress());
            taskMap.put("deadline", task.getDeadline() != null ? 
                task.getDeadline().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
            taskMap.put("created_at", task.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            taskMap.put("completion_time", task.getCompletionTime() != null ? 
                task.getCompletionTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
            
            // 获取指派人信息
            if (task.getAssignedTo() != null) {
                govUserRepository.findById(task.getAssignedTo()).ifPresent(user -> {
                    Map<String, Object> assigneeMap = new HashMap<>();
                    assigneeMap.put("id", user.getGovUserId());
                    assigneeMap.put("name", user.getUsername());
                    assigneeMap.put("department", user.getDepartment());
                    taskMap.put("assigned_to", assigneeMap);
                });
            }
            
            return taskMap;
        }).collect(Collectors.toList());
        
        PageResult<Map<String, Object>> result = new PageResult<>();
        result.setList(taskList);
        result.setTotal(taskPage.getTotalElements());
        result.setPage(page);
        result.setPageSize(pageSize);
        
        return result;
    }
    
    @Transactional
    public LawEnforcementTask createTask(Map<String, Object> requestData, Integer createdBy) {
        // 生成任务编号
        String today = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long taskCount = taskRepository.count() + 1;
        String taskCode = String.format("TASK-%s-%03d", today, taskCount);
        
        LawEnforcementTask task = new LawEnforcementTask();
        task.setTaskCode(taskCode);
        task.setTitle((String) requestData.get("title"));
        task.setDescription((String) requestData.get("description"));
        task.setTaskType((String) requestData.get("task_type"));
        
        String priority = (String) requestData.getOrDefault("priority", "medium");
        task.setPriority(LawEnforcementTask.Priority.valueOf(priority.toUpperCase()));
        
        task.setLongitude(Float.parseFloat(requestData.get("longitude").toString()));
        task.setLatitude(Float.parseFloat(requestData.get("latitude").toString()));
        task.setAddress((String) requestData.get("address"));
        
        if (requestData.get("assigned_to") != null) {
            task.setAssignedTo(Integer.parseInt(requestData.get("assigned_to").toString()));
            task.setAssignedBy(createdBy);
        }
        
        if (requestData.get("deadline") != null) {
            task.setDeadline(LocalDateTime.parse((String) requestData.get("deadline")));
        }
        
        task.setCreatedBy(createdBy);
        task.setStatus(LawEnforcementTask.Status.PENDING);
        
        LawEnforcementTask savedTask = taskRepository.save(task);
        
        // 记录历史
        TaskHistory history = new TaskHistory();
        history.setTaskId(savedTask.getTaskId());
        history.setAction("create");
        history.setDescription("创建任务: " + task.getTitle());
        history.setPerformedBy(createdBy);
        history.setNewStatus("pending");
        historyRepository.save(history);
        
        return savedTask;
    }
    
    @Transactional
    public void addTaskComment(Integer taskId, Map<String, Object> commentData, Integer createdBy) {
        TaskComment comment = new TaskComment();
        comment.setTaskId(taskId);
        comment.setContent((String) commentData.get("content"));
        
        String commentType = (String) commentData.getOrDefault("comment_type", "comment");
        comment.setCommentType(TaskComment.CommentType.valueOf(commentType.toUpperCase()));
        
        comment.setCreatedBy(createdBy);
        commentRepository.save(comment);
        
        // 记录历史
        TaskHistory history = new TaskHistory();
        history.setTaskId(taskId);
        history.setAction("comment");
        history.setDescription("添加评论: " + ((String) commentData.get("content")).substring(0, Math.min(50, ((String) commentData.get("content")).length())));
        history.setPerformedBy(createdBy);
        historyRepository.save(history);
    }
    
    public List<Map<String, Object>> getTasksForMap(
            Float minLng, Float minLat, Float maxLng, Float maxLat,
            String status, String taskType) {
        
        List<LawEnforcementTask> tasks = taskRepository.findAll().stream()
            .filter(task -> task.getLongitude() >= minLng && task.getLongitude() <= maxLng)
            .filter(task -> task.getLatitude() >= minLat && task.getLatitude() <= maxLat)
            .filter(task -> status == null || task.getStatus().name().equalsIgnoreCase(status))
            .filter(task -> taskType == null || task.getTaskType().equals(taskType))
            .collect(Collectors.toList());
        
        return tasks.stream().map(task -> {
            Map<String, Object> taskMap = new HashMap<>();
            taskMap.put("id", task.getTaskId());
            taskMap.put("task_code", task.getTaskCode());
            taskMap.put("title", task.getTitle());
            taskMap.put("task_type", task.getTaskType());
            taskMap.put("priority", task.getPriority().name().toLowerCase());
            taskMap.put("status", task.getStatus().name().toLowerCase());
            taskMap.put("longitude", task.getLongitude());
            taskMap.put("latitude", task.getLatitude());
            taskMap.put("address", task.getAddress());
            taskMap.put("deadline", task.getDeadline() != null ? 
                task.getDeadline().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) : null);
            
            if (task.getAssignedTo() != null) {
                govUserRepository.findById(task.getAssignedTo())
                    .ifPresent(user -> taskMap.put("assigned_to", user.getUsername()));
            }
            
            return taskMap;
        }).collect(Collectors.toList());
    }
    
    public Map<String, Object> getGovernmentDashboard() {
        Map<String, Object> dashboard = new HashMap<>();
        
        // 任务统计
        long totalTasks = taskRepository.count();
        long pendingTasks = taskRepository.findAll().stream()
            .filter(t -> t.getStatus() == LawEnforcementTask.Status.PENDING)
            .count();
        long inProgressTasks = taskRepository.findAll().stream()
            .filter(t -> t.getStatus() == LawEnforcementTask.Status.IN_PROGRESS)
            .count();
        long completedTasks = taskRepository.findAll().stream()
            .filter(t -> t.getStatus() == LawEnforcementTask.Status.COMPLETED)
            .count();
        
        dashboard.put("total_tasks", totalTasks);
        dashboard.put("pending_tasks", pendingTasks);
        dashboard.put("in_progress_tasks", inProgressTasks);
        dashboard.put("completed_tasks", completedTasks);
        
        // 按优先级统计
        long highPriority = taskRepository.findAll().stream()
            .filter(t -> t.getPriority() == LawEnforcementTask.Priority.HIGH)
            .count();
        long mediumPriority = taskRepository.findAll().stream()
            .filter(t -> t.getPriority() == LawEnforcementTask.Priority.MEDIUM)
            .count();
        long lowPriority = taskRepository.findAll().stream()
            .filter(t -> t.getPriority() == LawEnforcementTask.Priority.LOW)
            .count();
        
        dashboard.put("high_priority_tasks", highPriority);
        dashboard.put("medium_priority_tasks", mediumPriority);
        dashboard.put("low_priority_tasks", lowPriority);
        
        // 今日到期任务
        LocalDateTime today = LocalDateTime.now();
        LocalDateTime tomorrow = today.plusDays(1);
        List<LawEnforcementTask> dueToday = taskRepository.findAll().stream()
            .filter(task -> task.getDeadline() != null && 
                !task.getDeadline().isBefore(today) && 
                task.getDeadline().isBefore(tomorrow))
            .collect(Collectors.toList());
        dashboard.put("due_today_tasks", dueToday.size());
        
        // 最近任务列表
        List<Map<String, Object>> recentTasks = taskRepository.findAll().stream()
            .sorted((t1, t2) -> t2.getCreatedAt().compareTo(t1.getCreatedAt()))
            .limit(5)
            .map(task -> {
                Map<String, Object> taskMap = new HashMap<>();
                taskMap.put("id", task.getTaskId());
                taskMap.put("title", task.getTitle());
                taskMap.put("status", task.getStatus().name().toLowerCase());
                taskMap.put("priority", task.getPriority().name().toLowerCase());
                taskMap.put("created_at", task.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                return taskMap;
            })
            .collect(Collectors.toList());
        dashboard.put("recent_tasks", recentTasks);
        
        return dashboard;
    }
    
    public List<Map<String, Object>> getTaskComments(Integer taskId) {
        List<TaskComment> comments = commentRepository.findByTaskIdOrderByCreatedAtAsc(taskId);
        
        return comments.stream().map(comment -> {
            Map<String, Object> commentMap = new HashMap<>();
            commentMap.put("id", comment.getCommentId());
            commentMap.put("content", comment.getContent());
            commentMap.put("comment_type", comment.getCommentType().name().toLowerCase());
            commentMap.put("created_at", comment.getCreatedAt() != null ? 
                comment.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
            
            // 获取评论者信息
            if (comment.getCreatedBy() != null) {
                govUserRepository.findById(comment.getCreatedBy()).ifPresent(user -> {
                    commentMap.put("author", user.getUsername());
                    commentMap.put("department", user.getDepartment());
                });
            }
            
            return commentMap;
        }).collect(Collectors.toList());
    }
    
    public List<Map<String, Object>> getTaskHistory(Integer taskId) {
        List<TaskHistory> histories = historyRepository.findByTaskIdOrderByPerformedAtDesc(taskId);
        
        return histories.stream().map(history -> {
            Map<String, Object> historyMap = new HashMap<>();
            historyMap.put("id", history.getHistoryId());
            historyMap.put("action", history.getAction());
            historyMap.put("description", history.getDescription());
            historyMap.put("old_status", history.getOldStatus());
            historyMap.put("new_status", history.getNewStatus());
            historyMap.put("created_at", history.getPerformedAt() != null ? 
                history.getPerformedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
            
            // 获取操作者信息
            if (history.getPerformedBy() != null) {
                govUserRepository.findById(history.getPerformedBy()).ifPresent(user -> {
                    historyMap.put("operator", user.getUsername());
                });
            }
            
            return historyMap;
        }).collect(Collectors.toList());
    }
    
    public Map<String, Object> getTaskStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // 获取所有任务
        List<LawEnforcementTask> allTasks = taskRepository.findAll();
        
        // 总体统计 - 使用前端期望的字段名
        long totalTasks = allTasks.size();
        stats.put("total", totalTasks);
        
        // 按状态统计 - 使用扁平化结构
        long pending = allTasks.stream()
            .filter(t -> t.getStatus() == LawEnforcementTask.Status.PENDING).count();
        long inProgress = allTasks.stream()
            .filter(t -> t.getStatus() == LawEnforcementTask.Status.IN_PROGRESS || 
                        t.getStatus() == LawEnforcementTask.Status.ASSIGNED).count();
        long completed = allTasks.stream()
            .filter(t -> t.getStatus() == LawEnforcementTask.Status.COMPLETED).count();
        
        stats.put("pending", pending);
        stats.put("in_progress", inProgress);
        stats.put("completed", completed);
        
        // 按任务类型统计 - 前端需要的 by_type 结构
        Map<String, Long> typeStats = new HashMap<>();
        typeStats.put("inspection", allTasks.stream()
            .filter(t -> "inspection".equals(t.getTaskType())).count());
        typeStats.put("enforcement", allTasks.stream()
            .filter(t -> "enforcement".equals(t.getTaskType())).count());
        typeStats.put("special", allTasks.stream()
            .filter(t -> "special".equals(t.getTaskType())).count());
        typeStats.put("complaint", allTasks.stream()
            .filter(t -> "complaint".equals(t.getTaskType())).count());
        typeStats.put("other", allTasks.stream()
            .filter(t -> !"inspection".equals(t.getTaskType()) && 
                        !"enforcement".equals(t.getTaskType()) && 
                        !"special".equals(t.getTaskType()) && 
                        !"complaint".equals(t.getTaskType())).count());
        stats.put("by_type", typeStats);
        
        // 按优先级统计 - 前端需要的 by_priority 结构
        Map<String, Long> priorityStats = new HashMap<>();
        priorityStats.put("urgent", allTasks.stream()
            .filter(t -> t.getPriority() == LawEnforcementTask.Priority.URGENT).count());
        priorityStats.put("high", allTasks.stream()
            .filter(t -> t.getPriority() == LawEnforcementTask.Priority.HIGH).count());
        priorityStats.put("medium", allTasks.stream()
            .filter(t -> t.getPriority() == LawEnforcementTask.Priority.MEDIUM).count());
        priorityStats.put("low", allTasks.stream()
            .filter(t -> t.getPriority() == LawEnforcementTask.Priority.LOW).count());
        stats.put("by_priority", priorityStats);
        
        // 评论总数
        long totalComments = commentRepository.count();
        stats.put("total_comments", totalComments);
        
        return stats;
    }
    
    @Transactional
    public void deleteTask(Integer taskId) {
        LawEnforcementTask task = taskRepository.findById(taskId)
            .orElseThrow(() -> new RuntimeException("任务不存在"));
        
        // 删除相关的评论和历史记录
        commentRepository.findByTaskIdOrderByCreatedAtDesc(taskId)
            .forEach(comment -> commentRepository.delete(comment));
        historyRepository.findByTaskIdOrderByPerformedAtDesc(taskId)
            .forEach(history -> historyRepository.delete(history));
        
        taskRepository.delete(task);
    }
    
    @Transactional
    public void assignTask(Integer taskId, Integer assignedTo, Integer assignedBy) {
        LawEnforcementTask task = taskRepository.findById(taskId)
            .orElseThrow(() -> new RuntimeException("任务不存在"));
        
        task.setAssignedTo(assignedTo);
        task.setAssignedBy(assignedBy);
        task.setStatus(LawEnforcementTask.Status.IN_PROGRESS);
        taskRepository.save(task);
        
        // 记录历史
        TaskHistory history = new TaskHistory();
        history.setTaskId(taskId);
        history.setAction("assign");
        history.setDescription("任务分配给用户: " + assignedTo);
        history.setPerformedBy(assignedBy);
        history.setOldStatus(task.getStatus().name().toLowerCase());
        history.setNewStatus("in_progress");
        historyRepository.save(history);
    }
}
