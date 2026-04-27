package com.panorama.controller;

import com.panorama.common.BaseResponse;
import com.panorama.dto.PanoramaUploadRequest;
import com.panorama.service.LocationService;
import com.panorama.service.PanoramaService;
import com.panorama.service.PreviewImageService;
import com.panorama.service.TimeMachineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/panorama")
@RequiredArgsConstructor
public class PanoramaController {
    
    private final LocationService locationService;
    private final PanoramaService panoramaService;
    private final PreviewImageService previewImageService;
    private final TimeMachineService timeMachineService;
    
    /**
     * 获取所有全景图(管理员)
     */
    @GetMapping("/panoramas")
    public BaseResponse<List<Map<String, Object>>> getAllPanoramas() {
        return BaseResponse.success(panoramaService.getAllPanoramas());
    }
    
    /**
     * 获取可用全景图列表(未关联地点的)
     */
    @GetMapping("/available-panoramas")
    public BaseResponse<List<Map<String, Object>>> getAvailablePanoramas() {
        return BaseResponse.success(panoramaService.getAvailablePanoramas());
    }
    
    /**
     * 上传全景图
     */
    @PostMapping("/upload")
    public BaseResponse<Map<String, Object>> uploadPanorama(@RequestBody @Valid PanoramaUploadRequest request) {
        try {
            Map<String, Object> result = new HashMap<>();
            result.put("message", "全景图上传成功");
            result.put("panoramaId", request.getPanoramaImageId());
            return BaseResponse.success(result);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 关联全景图到地点
     */
    @PostMapping("/{panoramaId}/link-location")
    public BaseResponse<Void> linkPanoramaToLocation(
            @PathVariable Integer panoramaId,
            @RequestBody Map<String, Object> requestData) {
        try {
            Integer locationId = (Integer) requestData.get("location_id");
            @SuppressWarnings("unchecked")
            List<Integer> previewImageIds = (List<Integer>) requestData.get("preview_image_ids");
            
            // TODO: 实现关联逻辑
            return BaseResponse.success("关联成功", null);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取全景图的预览图列表
     */
    @GetMapping("/{panoramaId}/previews")
    public BaseResponse<List<Map<String, Object>>> getPreviewImages(@PathVariable Integer panoramaId) {
        try {
            List<Map<String, Object>> previews = previewImageService.getPreviewImages(panoramaId);
            return BaseResponse.success(previews);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取预览图失败: " + e.getMessage());
        }
    }
    
    /**
     * 添加预览图
     */
    @PostMapping("/{panoramaId}/previews")
    public BaseResponse<Map<String, Object>> addPreviewImage(
            @PathVariable Integer panoramaId,
            @RequestBody Map<String, Object> requestData) {
        try {
            Integer imageId = (Integer) requestData.get("image_id");
            Integer sortOrder = requestData.get("sort_order") != null ? 
                (Integer) requestData.get("sort_order") : 0;
            
            Map<String, Object> result = previewImageService.addPreviewImage(panoramaId, imageId, sortOrder);
            return BaseResponse.success(result);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 删除预览图
     */
    @DeleteMapping("/previews/{previewId}")
    public BaseResponse<Void> deletePreviewImage(@PathVariable Integer previewId) {
        try {
            previewImageService.deletePreviewImage(previewId);
            return BaseResponse.success("预览图删除成功", null);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取地点的时光机数据(不同时间段的全景图)
     */
    @GetMapping("/timemachine/{locationId}")
    public BaseResponse<List<Map<String, Object>>> getTimeMachineData(@PathVariable Integer locationId) {
        try {
            List<Map<String, Object>> history = timeMachineService.getLocationHistory(locationId);
            return BaseResponse.success(history);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取时光机数据失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取时间机器数据的预览图片
     */
    @GetMapping("/timemachine/previews/{panoramaId}")
    public BaseResponse<List<String>> getTimeMachinePreviews(@PathVariable Integer panoramaId) {
        try {
            List<String> previews = timeMachineService.getTimeMachinePreviews(panoramaId);
            return BaseResponse.success(previews);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取时间机器预览失败: " + e.getMessage());
        }
    }
}
