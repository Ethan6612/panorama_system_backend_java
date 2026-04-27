package com.panorama.service;

import com.panorama.entity.Location;
import com.panorama.entity.Panorama;
import com.panorama.entity.PanoramaPreviewImages;
import com.panorama.repository.LocationRepository;
import com.panorama.repository.PanoramaPreviewImagesRepository;
import com.panorama.repository.PanoramaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TimeMachineService {
    
    private final LocationRepository locationRepository;
    private final PanoramaRepository panoramaRepository;
    private final PanoramaPreviewImagesRepository previewImagesRepository;
    
    public List<Map<String, Object>> getLocationHistory(Integer locationId) {
        // 获取地点信息
        Location location = locationRepository.findById(locationId)
            .orElseThrow(() -> new RuntimeException("地点不存在"));
        
        // 如果地点没有关联全景图，返回空列表
        if (location.getPanoramaId() == null) {
            return List.of();
        }
        
        // 获取该地点关联的全景图
        Panorama panorama = panoramaRepository.findById(location.getPanoramaId())
            .orElseThrow(() -> new RuntimeException("全景图不存在"));
        
        // 构建返回数据
        Map<String, Object> historyMap = new HashMap<>();
        historyMap.put("id", "tm_" + panorama.getPanoramaId());
        historyMap.put("panorama_id", panorama.getPanoramaId());
        historyMap.put("panorama_image", "/api/images/" + panorama.getPanoramaImageId());
        historyMap.put("thumbnail", "/api/images/" + panorama.getThumbnailImageId());
        historyMap.put("timestamp", panorama.getShootTime() != null ? 
            panorama.getShootTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
        historyMap.put("year", panorama.getShootTime() != null ? panorama.getShootTime().getYear() : null);
        historyMap.put("month", panorama.getShootTime() != null ? panorama.getShootTime().getMonthValue() : null);
        historyMap.put("description", panorama.getDescription());
        historyMap.put("longitude", panorama.getLongitude());
        historyMap.put("latitude", panorama.getLatitude());
        historyMap.put("address", location.getAddress());
        
        // 注意：images 字段需要由前端通过 /api/panorama/{panoramaId}/previews 接口获取
        // 这里不直接返回，避免N+1查询问题
        historyMap.put("images", List.of());
        
        return List.of(historyMap);
    }
    
    public Map<String, Object> getPanoramaAtTime(Integer locationId, String timestamp) {
        LocalDateTime targetTime = LocalDateTime.parse(timestamp, 
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        
        // 查找最接近指定时间的全景图
        Panorama closestPanorama = panoramaRepository.findAll().stream()
            .filter(p -> p.getShootTime() != null)
            .min((p1, p2) -> {
                long diff1 = Math.abs(java.time.Duration.between(p1.getShootTime(), targetTime).toMillis());
                long diff2 = Math.abs(java.time.Duration.between(p2.getShootTime(), targetTime).toMillis());
                return Long.compare(diff1, diff2);
            })
            .orElse(null);
        
        if (closestPanorama == null) {
            throw new RuntimeException("未找到该时间点的全景图");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("panorama_id", closestPanorama.getPanoramaId());
        result.put("panorama_image", "/api/images/" + closestPanorama.getPanoramaImageId());
        result.put("thumbnail", "/api/images/" + closestPanorama.getThumbnailImageId());
        result.put("shoot_time", closestPanorama.getShootTime().format(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        result.put("description", closestPanorama.getDescription());
        result.put("longitude", closestPanorama.getLongitude());
        result.put("latitude", closestPanorama.getLatitude());
        
        return result;
    }
    
    public List<Map<String, Object>> getAvailableTimePoints(Integer locationId) {
        // 获取所有可用的时间点
        List<LocalDateTime> timePoints = panoramaRepository.findAll().stream()
            .filter(p -> p.getShootTime() != null)
            .map(Panorama::getShootTime)
            .distinct()
            .sorted()
            .collect(Collectors.toList());
        
        return timePoints.stream().map(time -> {
            Map<String, Object> timeMap = new HashMap<>();
            timeMap.put("timestamp", time.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            timeMap.put("label", time.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")));
            return timeMap;
        }).collect(Collectors.toList());
    }
    
    /**
     * 获取时间机器数据的预览图片
     */
    public List<String> getTimeMachinePreviews(Integer panoramaId) {
        // 获取全景图的预览图
        List<PanoramaPreviewImages> previews = previewImagesRepository
            .findByPanoramaIdOrderBySortOrderAsc(panoramaId);
        
        return previews.stream()
            .map(preview -> "/api/images/" + preview.getPreviewImageId())
            .collect(Collectors.toList());
    }
}
