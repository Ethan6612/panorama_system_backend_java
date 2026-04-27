package com.panorama.service;

import com.panorama.entity.PanoramaPreviewImages;
import com.panorama.repository.ImageStorageRepository;
import com.panorama.repository.PanoramaPreviewImagesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PreviewImageService {
    
    private final PanoramaPreviewImagesRepository previewImagesRepository;
    private final ImageStorageRepository imageStorageRepository;
    
    public List<Map<String, Object>> getPreviewImages(Integer panoramaId) {
        List<PanoramaPreviewImages> previews = previewImagesRepository
            .findByPanoramaIdOrderBySortOrderAsc(panoramaId);
        
        return previews.stream().map(preview -> {
            Map<String, Object> previewMap = new HashMap<>();
            previewMap.put("id", preview.getPreviewImageId());
            previewMap.put("url", "/api/images/" + preview.getPreviewImageId());
            previewMap.put("sort_order", preview.getSortOrder());
            previewMap.put("created_at", preview.getCreatedAt() != null ? 
                preview.getCreatedAt().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
            return previewMap;
        }).collect(Collectors.toList());
    }
    
    @Transactional
    public Map<String, Object> addPreviewImage(Integer panoramaId, Integer imageId, Integer sortOrder) {
        // 验证图片是否存在
        if (imageStorageRepository.findById(imageId).isEmpty()) {
            throw new RuntimeException("图片不存在");
        }
        
        PanoramaPreviewImages preview = new PanoramaPreviewImages();
        preview.setPanoramaId(panoramaId);
        preview.setPreviewImageId(imageId);
        preview.setSortOrder(sortOrder != null ? sortOrder : 0);
        
        PanoramaPreviewImages saved = previewImagesRepository.save(preview);
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", saved.getPreviewImageId());
        result.put("url", "/api/images/" + saved.getPreviewImageId());
        result.put("sort_order", saved.getSortOrder());
        
        return result;
    }
    
    @Transactional
    public void deletePreviewImage(Integer previewId) {
        PanoramaPreviewImages preview = previewImagesRepository.findById(previewId)
            .orElseThrow(() -> new RuntimeException("预览图不存在"));
        
        previewImagesRepository.delete(preview);
    }
    
    /**
     * 获取全景图的预览图片URL列表
     */
    public List<String> getPanoramaPreviews(Integer panoramaId) {
        List<PanoramaPreviewImages> previews = previewImagesRepository
            .findByPanoramaIdOrderBySortOrderAsc(panoramaId);
        
        return previews.stream()
            .map(preview -> "/api/images/" + preview.getPreviewImageId())
            .collect(Collectors.toList());
    }
    
    /**
     * 为全景图添加预览图
     */
    @Transactional
    public Map<String, Object> addPanoramaPreview(Integer panoramaId, List<Integer> previewImageIds) {
        // 检查最大排序值
        Integer maxSort = previewImagesRepository.findMaxSortOrderByPanoramaId(panoramaId);
        int sortOrder = (maxSort != null ? maxSort : 0) + 1;
        
        int addedCount = 0;
        for (Integer imageId : previewImageIds) {
            // 验证图片是否存在
            if (imageStorageRepository.findById(imageId).isPresent()) {
                PanoramaPreviewImages preview = new PanoramaPreviewImages();
                preview.setPanoramaId(panoramaId);
                preview.setPreviewImageId(imageId);
                preview.setSortOrder(sortOrder++);
                previewImagesRepository.save(preview);
                addedCount++;
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("message", "成功添加 " + addedCount + " 张预览图");
        result.put("panorama_id", panoramaId);
        result.put("added_count", addedCount);
        
        return result;
    }
    
    /**
     * 移除全景图的预览图
     */
    @Transactional
    public Map<String, Object> removePanoramaPreview(Integer panoramaId, List<Integer> previewImageIds) {
        int removedCount = 0;
        for (Integer imageId : previewImageIds) {
            List<PanoramaPreviewImages> previews = previewImagesRepository
                .findByPanoramaIdAndPreviewImageId(panoramaId, imageId);
            if (!previews.isEmpty()) {
                previewImagesRepository.deleteAll(previews);
                removedCount++;
            }
        }
        
        // 重新排序剩余的预览图
        List<PanoramaPreviewImages> remaining = previewImagesRepository
            .findByPanoramaIdOrderBySortOrderAsc(panoramaId);
        for (int i = 0; i < remaining.size(); i++) {
            remaining.get(i).setSortOrder(i + 1);
            previewImagesRepository.save(remaining.get(i));
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("message", "成功移除 " + removedCount + " 张预览图");
        result.put("panorama_id", panoramaId);
        result.put("removed_count", removedCount);
        
        return result;
    }
    
    /**
     * 重新排序全景图的预览图
     */
    @Transactional
    public Map<String, Object> reorderPanoramaPreviews(Integer panoramaId, List<Integer> previewOrder) {
        for (int i = 0; i < previewOrder.size(); i++) {
            Integer imageId = previewOrder.get(i);
            List<PanoramaPreviewImages> previews = previewImagesRepository
                .findByPanoramaIdAndPreviewImageId(panoramaId, imageId);
            if (!previews.isEmpty()) {
                previews.get(0).setSortOrder(i + 1);
                previewImagesRepository.save(previews.get(0));
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("panorama_id", panoramaId);
        result.put("preview_count", previewOrder.size());
        
        return result;
    }
}
