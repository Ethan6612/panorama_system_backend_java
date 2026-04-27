package com.panorama.controller;

import com.panorama.common.BaseResponse;
import com.panorama.common.PageResult;
import com.panorama.dto.GovernmentLoginRequest;
import com.panorama.service.GovernmentAuthService;
import com.panorama.service.GovernmentTaskService;
import com.panorama.service.LawEnforcementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/government")
@RequiredArgsConstructor
public class GovernmentController {
    
    private final LawEnforcementService lawEnforcementService;
    private final GovernmentAuthService governmentAuthService;
    private final GovernmentTaskService governmentTaskService;
    
    /**
     * 获取任务列表
     */
    @GetMapping("/tasks")
    public BaseResponse<PageResult<Map<String, Object>>> getTasks(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String task_type,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) Integer assigned_to,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            PageResult<Map<String, Object>> result = lawEnforcementService.getTaskList(
                status, task_type, priority, assigned_to, page, pageSize);
            return BaseResponse.success(result);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取任务列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建执法任务
     */
    @PostMapping("/tasks")
    public BaseResponse<Map<String, Object>> createTask(
            @RequestBody Map<String, Object> requestData,
            @RequestParam(defaultValue = "1") Integer created_by) {
        try {
            lawEnforcementService.createTask(requestData, created_by);
            return BaseResponse.success("任务创建成功", null);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 添加任务评论
     */
    @PostMapping("/tasks/{taskId}/comments")
    public BaseResponse<Void> addComment(
            @PathVariable Integer taskId,
            @RequestBody Map<String, Object> commentData,
            @RequestParam(defaultValue = "1") Integer created_by) {
        try {
            lawEnforcementService.addTaskComment(taskId, commentData, created_by);
            return BaseResponse.success("评论添加成功", null);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取地图范围内的任务点
     */
    @GetMapping("/tasks/map")
    public BaseResponse<List<Map<String, Object>>> getTasksForMap(
            @RequestParam Float min_longitude,
            @RequestParam Float min_latitude,
            @RequestParam Float max_longitude,
            @RequestParam Float max_latitude,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String task_type) {
        try {
            List<Map<String, Object>> tasks = lawEnforcementService.getTasksForMap(
                min_longitude, min_latitude, max_longitude, max_latitude, status, task_type);
            return BaseResponse.success(tasks);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取地图任务点失败: " + e.getMessage());
        }
    }
    
    /**
     * 政府用户登录
     */
    @PostMapping("/login")
    public BaseResponse<Map<String, Object>> login(@Valid @RequestBody GovernmentLoginRequest request) {
        try {
            Map<String, Object> result = governmentAuthService.login(request.getUsername(), request.getPassword());
            return BaseResponse.success(result);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取任务详情
     */
    @GetMapping("/tasks/{taskId}")
    public BaseResponse<Map<String, Object>> getTaskDetail(@PathVariable Integer taskId) {
        try {
            Map<String, Object> task = governmentTaskService.getTaskDetail(taskId);
            return BaseResponse.success(task);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 更新任务
     */
    @PutMapping("/tasks/{taskId}")
    public BaseResponse<Void> updateTask(
            @PathVariable Integer taskId,
            @RequestBody Map<String, Object> updateData,
            @RequestParam(defaultValue = "1") Integer userId) {
        try {
            governmentTaskService.updateTask(taskId, updateData, userId);
            return BaseResponse.success("任务更新成功", null);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 政府执法端仪表盘
     */
    @GetMapping("/dashboard")
    public BaseResponse<Map<String, Object>> getDashboard() {
        try {
            Map<String, Object> dashboard = lawEnforcementService.getGovernmentDashboard();
            return BaseResponse.success(dashboard);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取仪表盘数据失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取任务评论列表
     */
    @GetMapping("/tasks/{taskId}/comments")
    public BaseResponse<List<Map<String, Object>>> getTaskComments(@PathVariable Integer taskId) {
        try {
            List<Map<String, Object>> comments = lawEnforcementService.getTaskComments(taskId);
            return BaseResponse.success(comments);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取评论列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取任务历史记录
     */
    @GetMapping("/tasks/{taskId}/history")
    public BaseResponse<List<Map<String, Object>>> getTaskHistory(@PathVariable Integer taskId) {
        try {
            List<Map<String, Object>> history = lawEnforcementService.getTaskHistory(taskId);
            return BaseResponse.success(history);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取历史记录失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取任务统计数据
     */
    @GetMapping("/tasks/statistics")
    public BaseResponse<Map<String, Object>> getTaskStatistics() {
        try {
            Map<String, Object> stats = lawEnforcementService.getTaskStatistics();
            return BaseResponse.success(stats);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取统计数据失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除任务
     */
    @DeleteMapping("/tasks/{taskId}")
    public BaseResponse<Void> deleteTask(@PathVariable Integer taskId) {
        try {
            lawEnforcementService.deleteTask(taskId);
            return BaseResponse.success("任务删除成功", null);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取政府端所有全景数据
     */
    @GetMapping("/panoramas/all")
    public BaseResponse<List<Map<String, Object>>> getAllPanoramasGov(
            @RequestParam(required = false) Integer zoom_level,
            @RequestParam(required = false) String bounds) {
        try {
            List<Map<String, Object>> panoramas = governmentTaskService.getAllPanoramasGov(zoom_level, bounds);
            return BaseResponse.success(panoramas);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取全景数据失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取政府执法人员列表
     */
    @GetMapping("/users")
    public BaseResponse<List<Map<String, Object>>> getGovernmentUsers(
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String role) {
        try {
            List<Map<String, Object>> users = governmentAuthService.getGovernmentUsers(department, role);
            return BaseResponse.success(users);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取用户列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 分配任务
     */
    @PostMapping("/tasks/{taskId}/assign")
    public BaseResponse<Void> assignTask(
            @PathVariable Integer taskId,
            @RequestBody Map<String, Object> requestData,
            @RequestParam(defaultValue = "1") Integer assignedBy) {
        try {
            Integer assignedTo = (Integer) requestData.get("assigned_to");
            lawEnforcementService.assignTask(taskId, assignedTo, assignedBy);
            return BaseResponse.success("任务分配成功", null);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
}
