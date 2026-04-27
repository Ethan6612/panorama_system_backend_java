package com.panorama.controller;

import com.panorama.common.BaseResponse;
import com.panorama.common.PageResult;
import com.panorama.dto.ReviewRequest;
import com.panorama.service.BatchOperationService;
import com.panorama.service.DashboardService;
import com.panorama.service.OperationLogQueryService;
import com.panorama.service.PanoramaManagementService;
import com.panorama.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/manager")
@RequiredArgsConstructor
public class ManagerController {
    
    private final PanoramaManagementService panoramaManagementService;
    private final DashboardService dashboardService;
    private final OperationLogQueryService operationLogQueryService;
    private final BatchOperationService batchOperationService;
    private final UserService userService;
    
    /**
     * 获取数据列表
     */
    @GetMapping("/data/list")
    public BaseResponse<PageResult<Map<String, Object>>> getDataList(
            @RequestParam(defaultValue = "all") String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            PageResult<Map<String, Object>> result = panoramaManagementService.getDataList(status, keyword, page, pageSize);
            return BaseResponse.success(result);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取数据列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 审核数据
     */
    @PostMapping("/data/{dataId}/review")
    public BaseResponse<Void> reviewData(
            @PathVariable Integer dataId,
            @Valid @RequestBody ReviewRequest request,
            @RequestParam(defaultValue = "admin") String operator) {
        try {
            panoramaManagementService.reviewData(dataId, request.getAction(), request.getComment(), operator);
            String msg = "approve".equals(request.getAction()) ? "审核通过" : "审核拒绝";
            return BaseResponse.success(msg, null);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 删除数据
     */
    @DeleteMapping("/data/{dataId}")
    public BaseResponse<Void> deleteData(
            @PathVariable Integer dataId,
            @RequestParam(defaultValue = "admin") String operator) {
        try {
            panoramaManagementService.deleteData(dataId, operator);
            return BaseResponse.success("删除成功", null);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 管理员仪表盘统计信息
     */
    @GetMapping("/dashboard/stats")
    public BaseResponse<Map<String, Object>> getDashboardStats() {
        return BaseResponse.success(dashboardService.getAdminDashboardStats());
    }
    
    /**
     * 获取操作日志
     */
    @GetMapping("/monitor/logs")
    public BaseResponse<Map<String, Object>> getOperationLogs(
            @RequestParam(required = false) String operator,
            @RequestParam(required = false) String actionType,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        try {
            java.time.LocalDateTime start = null;
            java.time.LocalDateTime end = null;
            
            if (startTime != null && !startTime.isEmpty()) {
                try {
                    start = java.time.LocalDateTime.parse(startTime, 
                        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                } catch (Exception e) {
                    // 尝试其他格式
                    start = java.time.LocalDateTime.parse(startTime, 
                        java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                }
            }
            if (endTime != null && !endTime.isEmpty()) {
                try {
                    end = java.time.LocalDateTime.parse(endTime,
                        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                } catch (Exception e) {
                    end = java.time.LocalDateTime.parse(endTime,
                        java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                }
            }
            
            List<Map<String, Object>> logs = operationLogQueryService.getOperationLogs(
                operator, actionType, start, end, page, pageSize);
            
            // 获取总数（需要重新查询）
            long total = operationLogQueryService.getOperationLogs(
                operator, actionType, start, end, 1, Integer.MAX_VALUE).size();
            
            // 返回分页格式
            Map<String, Object> result = new HashMap<>();
            result.put("list", logs);
            result.put("total", total);
            result.put("page", page);
            result.put("pageSize", pageSize);
            
            return BaseResponse.success(result);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取操作日志失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量删除地点
     */
    @PostMapping("/batch/delete-locations")
    public BaseResponse<Map<String, Object>> batchDeleteLocations(@RequestBody Map<String, Object> requestData) {
        try {
            @SuppressWarnings("unchecked")
            List<Integer> locationIds = (List<Integer>) requestData.get("location_ids");
            
            Map<String, Object> result = batchOperationService.batchDeleteLocations(locationIds);
            return BaseResponse.success(result);
        } catch (Exception e) {
            return BaseResponse.error("500", "批量删除失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量发布全景图
     */
    @PostMapping("/batch/publish-panoramas")
    public BaseResponse<Map<String, Object>> batchPublishPanoramas(@RequestBody Map<String, Object> requestData) {
        try {
            @SuppressWarnings("unchecked")
            List<Integer> panoramaIds = (List<Integer>) requestData.get("panorama_ids");
            
            Map<String, Object> result = batchOperationService.batchPublishPanoramas(panoramaIds);
            return BaseResponse.success(result);
        } catch (Exception e) {
            return BaseResponse.error("500", "批量发布失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取详细统计分析
     */
    @GetMapping("/analytics")
    public BaseResponse<Map<String, Object>> getDetailedAnalytics() {
        try {
            Map<String, Object> analytics = dashboardService.getDetailedAnalytics();
            return BaseResponse.success(analytics);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取统计分析失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户列表
     */
    @GetMapping("/users/list")
    public BaseResponse<Map<String, Object>> getUserList(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            Map<String, Object> result = userService.getUserList(role, keyword, page, pageSize);
            return BaseResponse.success(result);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取用户列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建用户
     */
    @PostMapping("/users")
    public BaseResponse<Map<String, Object>> createUser(@RequestBody Map<String, Object> userData) {
        try {
            Map<String, Object> result = userService.createUser(userData);
            return BaseResponse.success(result);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 更新用户信息
     */
    @PutMapping("/users/{userId}")
    public BaseResponse<Void> updateUser(
            @PathVariable Integer userId,
            @RequestBody Map<String, Object> updateData) {
        try {
            userService.updateUser(userId, updateData);
            return BaseResponse.success("用户更新成功", null);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 删除用户
     */
    @DeleteMapping("/users/{userId}")
    public BaseResponse<Void> deleteUser(@PathVariable Integer userId) {
        try {
            userService.deleteUser(userId);
            return BaseResponse.success("用户删除成功", null);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
}
