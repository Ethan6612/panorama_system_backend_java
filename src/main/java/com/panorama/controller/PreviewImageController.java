package com.panorama.controller;

import com.panorama.common.BaseResponse;
import com.panorama.service.PreviewImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/panorama")
@RequiredArgsConstructor
public class PreviewImageController {
    
    private final PreviewImageService previewImageService;
    
    /**
     * 为全景图添加预览图
     */
    @PostMapping("/{panoramaId}/add-preview")
    public BaseResponse<Map<String, Object>> addPanoramaPreview(
            @PathVariable Integer panoramaId,
            @RequestBody List<Integer> previewImageIds) {
        try {
            Map<String, Object> result = previewImageService.addPanoramaPreview(panoramaId, previewImageIds);
            return BaseResponse.success((String) result.get("message"), result);
        } catch (Exception e) {
            String errorMsg = e.getMessage() != null ? e.getMessage() : "添加预览图失败";
            return BaseResponse.error("400", errorMsg);
        }
    }
    
    /**
     * 移除全景图的预览图
     */
    @DeleteMapping("/{panoramaId}/remove-preview")
    public BaseResponse<Map<String, Object>> removePanoramaPreview(
            @PathVariable Integer panoramaId,
            @RequestBody List<Integer> previewImageIds) {
        try {
            Map<String, Object> result = previewImageService.removePanoramaPreview(panoramaId, previewImageIds);
            return BaseResponse.success((String) result.get("message"), result);
        } catch (Exception e) {
            String errorMsg = e.getMessage() != null ? e.getMessage() : "移除预览图失败";
            return BaseResponse.error("400", errorMsg);
        }
    }
    
    /**
     * 重新排序全景图的预览图
     */
    @PutMapping("/{panoramaId}/reorder-previews")
    public BaseResponse<Map<String, Object>> reorderPanoramaPreviews(
            @PathVariable Integer panoramaId,
            @RequestBody List<Integer> previewOrder) {
        try {
            Map<String, Object> result = previewImageService.reorderPanoramaPreviews(panoramaId, previewOrder);
            return BaseResponse.success("预览图排序更新成功", result);
        } catch (Exception e) {
            String errorMsg = e.getMessage() != null ? e.getMessage() : "更新预览图排序失败";
            return BaseResponse.error("400", errorMsg);
        }
    }
}
