package com.panorama.controller;

import com.panorama.common.BaseResponse;
import com.panorama.entity.ImageStorage;
import com.panorama.repository.ImageStorageRepository;
import com.panorama.service.ImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
public class ImageController {
    
    private final ImageService imageService;
    private final ImageStorageRepository imageStorageRepository;
    
    /**
     * 上传图片
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<Map<String, Object>> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam("image_type") String imageType,
            @RequestParam(value = "user_id", required = false) Integer userId) {
        try {
            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return BaseResponse.error("400", "只支持图片格式");
            }
            
            ImageStorage image = imageService.uploadImage(file, imageType, userId != null ? userId : 1);
            
            Map<String, Object> data = new HashMap<>();
            data.put("imageId", image.getImageId());
            data.put("filename", image.getFilename());
            data.put("mimeType", image.getMimeType());
            data.put("fileSize", image.getFileSize());
            data.put("imageType", image.getImageType().name());
            data.put("createdAt", image.getCreatedAt());
            
            return BaseResponse.success(data);
        } catch (Exception e) {
            return BaseResponse.error("500", "图片上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取图片
     */
    @GetMapping("/{imageId}")
    public ResponseEntity<byte[]> getImage(@PathVariable Integer imageId) {
        return imageStorageRepository.findById(imageId)
            .map(image -> ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.getMimeType()))
                .body(image.getFileData()))
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Base64上传图片
     */
    @PostMapping("/upload-base64")
    public BaseResponse<Map<String, Object>> uploadImageBase64(@RequestBody Map<String, Object> requestData) {
        try {
            String base64Data = (String) requestData.get("base64_data");
            String imageType = (String) requestData.get("image_type");
            Integer userId = requestData.get("user_id") != null ? 
                (Integer) requestData.get("user_id") : 1;
            
            if (base64Data == null || base64Data.isEmpty()) {
                return BaseResponse.error("400", "Base64数据不能为空");
            }
            
            // 解析Base64数据
            String base64Content = base64Data;
            String mimeType = "image/jpeg"; // 默认
            
            // 检查是否包含data URI前缀
            if (base64Data.startsWith("data:")) {
                int commaIndex = base64Data.indexOf(',');
                if (commaIndex > 0) {
                    mimeType = base64Data.substring(5, commaIndex).split(";")[0];
                    base64Content = base64Data.substring(commaIndex + 1);
                }
            }
            
            // 解码Base64
            byte[] imageBytes = java.util.Base64.getDecoder().decode(base64Content);
            
            // 保存图片
            ImageStorage image = imageService.saveImageFromBytes(imageBytes, mimeType, imageType, userId);
            
            Map<String, Object> data = new HashMap<>();
            data.put("imageId", image.getImageId());
            data.put("filename", image.getFilename());
            data.put("mimeType", image.getMimeType());
            data.put("fileSize", image.getFileSize());
            data.put("imageType", image.getImageType().name());
            data.put("createdAt", image.getCreatedAt());
            
            return BaseResponse.success(data);
        } catch (Exception e) {
            return BaseResponse.error("500", "Base64图片上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量上传图片
     */
    @PostMapping(value = "/upload-batch", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<Map<String, Object>> uploadImagesBatch(
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam("image_type") String imageType,
            @RequestParam(value = "user_id", required = false) Integer userId) {
        try {
            if (files == null || files.isEmpty()) {
                return BaseResponse.error("400", "请选择要上传的图片");
            }
            
            List<Map<String, Object>> uploadedImages = new java.util.ArrayList<>();
            int successCount = 0;
            int failedCount = 0;
            
            for (MultipartFile file : files) {
                try {
                    // 验证文件类型
                    String contentType = file.getContentType();
                    if (contentType == null || !contentType.startsWith("image/")) {
                        failedCount++;
                        continue;
                    }
                    
                    ImageStorage image = imageService.uploadImage(file, imageType, userId != null ? userId : 1);
                    
                    Map<String, Object> imageData = new HashMap<>();
                    imageData.put("imageId", image.getImageId());
                    imageData.put("filename", image.getFilename());
                    imageData.put("mimeType", image.getMimeType());
                    imageData.put("fileSize", image.getFileSize());
                    imageData.put("imageType", image.getImageType().name());
                    
                    uploadedImages.add(imageData);
                    successCount++;
                } catch (Exception e) {
                    failedCount++;
                }
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("successCount", successCount);
            result.put("failedCount", failedCount);
            result.put("total", files.size());
            result.put("images", uploadedImages);
            
            return BaseResponse.success(result);
        } catch (Exception e) {
            return BaseResponse.error("500", "批量上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取图片的base64编码
     */
    @GetMapping("/{imageId}/base64")
    public BaseResponse<Map<String, Object>> getImageBase64(@PathVariable Integer imageId) {
        try {
            ImageStorage image = imageStorageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("图片不存在"));
            
            String base64Data = java.util.Base64.getEncoder().encodeToString(image.getFileData());
            String dataUrl = "data:" + image.getMimeType() + ";base64," + base64Data;
            
            Map<String, Object> result = new HashMap<>();
            result.put("data_url", dataUrl);
            result.put("image_id", imageId);
            result.put("mime_type", image.getMimeType());
            
            return BaseResponse.success(result);
        } catch (Exception e) {
            String errorMsg = e.getMessage() != null ? e.getMessage() : "获取图片base64失败";
            return BaseResponse.error("404", errorMsg);
        }
    }
    
    /**
     * 获取图片详细信息
     */
    @GetMapping("/{imageId}/info")
    public BaseResponse<Map<String, Object>> getImageInfo(@PathVariable Integer imageId) {
        try {
            ImageStorage image = imageStorageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("图片不存在"));
            
            Map<String, Object> info = new HashMap<>();
            info.put("imageId", image.getImageId());
            info.put("filename", image.getFilename());
            info.put("mimeType", image.getMimeType());
            info.put("fileSize", image.getFileSize());
            info.put("imageType", image.getImageType().name());
            info.put("createdAt", image.getCreatedAt());
            info.put("createdBy", image.getCreatedBy());
            
            return BaseResponse.success(info);
        } catch (Exception e) {
            String errorMsg = e.getMessage() != null ? e.getMessage() : "获取图片信息失败";
            return BaseResponse.error("404", errorMsg);
        }
    }
}
