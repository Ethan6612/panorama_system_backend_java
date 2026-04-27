package com.panorama.controller;

import com.panorama.common.BaseResponse;
import com.panorama.dto.LocationCreateRequest;
import com.panorama.entity.Location;
import com.panorama.service.LocationService;
import com.panorama.service.TimeMachineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/panorama/locations")
@RequiredArgsConstructor
public class LocationController {
    
    private final LocationService locationService;
    private final TimeMachineService timeMachineService;
    
    /**
     * 获取所有地点列表
     */
    @GetMapping
    public BaseResponse<List<Map<String, Object>>> getLocations() {
        try {
            List<Map<String, Object>> locations = locationService.getAllLocations();
            return BaseResponse.success(locations);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取地点列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取单个地点详情
     */
    @GetMapping("/{locationId}")
    public BaseResponse<Map<String, Object>> getLocationById(@PathVariable Integer locationId) {
        try {
            Map<String, Object> location = locationService.getLocationById(locationId);
            return BaseResponse.success(location);
        } catch (Exception e) {
            String errorMsg = e.getMessage() != null ? e.getMessage() : "获取地点详情失败";
            return BaseResponse.error("400", errorMsg);
        }
    }
    
    /**
     * 创建新地点
     */
    @PostMapping
    public BaseResponse<Map<String, Object>> createLocation(
            @Valid @RequestBody LocationCreateRequest request) {
        try {
            Location location = locationService.createLocation(request);
            Map<String, Object> data = new HashMap<>();
            data.put("id", location.getLocationId());
            data.put("name", location.getName());
            data.put("panorama_id", location.getPanoramaId());
            return BaseResponse.success("地点创建成功", data);
        } catch (Exception e) {
            String errorMsg = e.getMessage() != null ? e.getMessage() : "地点创建失败";
            return BaseResponse.error("400", errorMsg);
        }
    }
    
    /**
     * 更新地点
     */
    @PutMapping("/{locationId}")
    public BaseResponse<Map<String, Object>> updateLocation(
            @PathVariable Integer locationId,
            @Valid @RequestBody LocationCreateRequest request) {
        try {
            Location location = locationService.updateLocation(locationId, request);
            return BaseResponse.success("地点更新成功", Map.of("id", locationId));
        } catch (Exception e) {
            String errorMsg = e.getMessage() != null ? e.getMessage() : "地点更新失败";
            return BaseResponse.error("400", errorMsg);
        }
    }
    
    /**
     * 删除地点
     */
    @DeleteMapping("/{locationId}")
    public BaseResponse<Void> deleteLocation(@PathVariable Integer locationId) {
        try {
            locationService.deleteLocation(locationId);
            return BaseResponse.success("地点删除成功", null);
        } catch (Exception e) {
            String errorMsg = e.getMessage() != null ? e.getMessage() : "地点删除失败";
            return BaseResponse.error("400", errorMsg);
        }
    }
    
    /**
     * 获取地点历史版本(时间机器)
     */
    @GetMapping("/{locationId}/history")
    public BaseResponse<List<Map<String, Object>>> getLocationHistory(@PathVariable Integer locationId) {
        try {
            List<Map<String, Object>> history = timeMachineService.getLocationHistory(locationId);
            return BaseResponse.success(history);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取历史版本失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取指定时间点的全景图
     */
    @GetMapping("/{locationId}/at-time")
    public BaseResponse<Map<String, Object>> getPanoramaAtTime(
            @PathVariable Integer locationId,
            @RequestParam String timestamp) {
        try {
            Map<String, Object> panorama = timeMachineService.getPanoramaAtTime(locationId, timestamp);
            return BaseResponse.success(panorama);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取可用的时间点列表
     */
    @GetMapping("/{locationId}/time-points")
    public BaseResponse<List<Map<String, Object>>> getAvailableTimePoints(@PathVariable Integer locationId) {
        try {
            List<Map<String, Object>> timePoints = timeMachineService.getAvailableTimePoints(locationId);
            return BaseResponse.success(timePoints);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取时间点列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 为地点关联全景图
     */
    @PostMapping("/{locationId}/attach-panorama")
    public BaseResponse<Map<String, Object>> attachPanoramaToLocation(
            @PathVariable Integer locationId,
            @RequestParam Integer panoramaId,
            @RequestParam(required = false) List<Integer> previewImageIds) {
        try {
            Map<String, Object> result = locationService.attachPanoramaToLocation(locationId, panoramaId, previewImageIds);
            return BaseResponse.success("全景图关联成功", result);
        } catch (Exception e) {
            String errorMsg = e.getMessage() != null ? e.getMessage() : "关联全景图失败";
            return BaseResponse.error("400", errorMsg);
        }
    }
    
    /**
     * 解除地点与全景图的关联
     */
    @PostMapping("/{locationId}/detach-panorama")
    public BaseResponse<Map<String, Object>> detachPanoramaFromLocation(@PathVariable Integer locationId) {
        try {
            Map<String, Object> result = locationService.detachPanoramaFromLocation(locationId);
            return BaseResponse.success("全景图关联已解除", result);
        } catch (Exception e) {
            String errorMsg = e.getMessage() != null ? e.getMessage() : "解除关联失败";
            return BaseResponse.error("400", errorMsg);
        }
    }
    
    /**
     * 检查地点删除的影响
     */
    @GetMapping("/{locationId}/delete-check")
    public BaseResponse<Map<String, Object>> checkLocationDeletion(@PathVariable Integer locationId) {
        try {
            Map<String, Object> checkResult = locationService.checkLocationDeletion(locationId);
            return BaseResponse.success(checkResult);
        } catch (Exception e) {
            String errorMsg = e.getMessage() != null ? e.getMessage() : "检查删除影响失败";
            return BaseResponse.error("500", errorMsg);
        }
    }
}
