package com.panorama.controller;

import com.panorama.common.BaseResponse;
import com.panorama.service.UserInteractionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserInteractionController {
    
    private final UserInteractionService userInteractionService;
    
    /**
     * 获取用户收藏列表
     */
    @GetMapping("/{userId}/favorites")
    public BaseResponse<List<Map<String, Object>>> getUserFavorites(@PathVariable Integer userId) {
        try {
            List<Map<String, Object>> favorites = userInteractionService.getUserFavorites(userId);
            return BaseResponse.success(favorites);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取收藏列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 添加收藏
     */
    @PostMapping("/{userId}/favorites")
    public BaseResponse<Void> addFavorite(
            @PathVariable Integer userId,
            @RequestBody Map<String, Object> requestData) {
        try {
            Integer locationId = (Integer) requestData.get("location_id");
            userInteractionService.addFavorite(userId, locationId);
            return BaseResponse.success("收藏成功", null);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 取消收藏
     */
    @DeleteMapping("/{userId}/favorites/{locationId}")
    public BaseResponse<Void> removeFavorite(
            @PathVariable Integer userId,
            @PathVariable Integer locationId) {
        try {
            userInteractionService.removeFavorite(userId, locationId);
            return BaseResponse.success("取消收藏成功", null);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取地点浏览统计
     */
    @GetMapping("/locations/{locationId}/views")
    public BaseResponse<Map<String, Object>> getViewStatistics(@PathVariable Integer locationId) {
        try {
            Map<String, Object> stats = userInteractionService.getViewStatistics(locationId);
            return BaseResponse.success(stats);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取浏览统计失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取收藏和浏览统计数据（商铺分析）
     */
    @GetMapping("/shop/analytics/stats")
    public BaseResponse<Map<String, Object>> getAnalyticsStats() {
        try {
            Map<String, Object> stats = userInteractionService.getAnalyticsStats();
            return BaseResponse.success(stats);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取统计数据失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取收藏和浏览趋势数据
     */
    @GetMapping("/shop/analytics/trends")
    public BaseResponse<List<Map<String, Object>>> getAnalyticsTrends(
            @RequestParam(defaultValue = "today") String timeRange) {
        try {
            List<Map<String, Object>> trends = userInteractionService.getAnalyticsTrends(timeRange);
            return BaseResponse.success(trends);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取趋势数据失败: " + e.getMessage());
        }
    }
}
