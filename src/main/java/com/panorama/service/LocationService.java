package com.panorama.service;

import com.panorama.dto.LocationCreateRequest;
import com.panorama.entity.Location;
import com.panorama.entity.Panorama;
import com.panorama.entity.PanoramaPreviewImages;
import com.panorama.repository.LocationRepository;
import com.panorama.repository.PanoramaPreviewImagesRepository;
import com.panorama.repository.PanoramaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LocationService {
    
    private final LocationRepository locationRepository;
    private final PanoramaRepository panoramaRepository;
    private final PanoramaPreviewImagesRepository previewImagesRepository;
    
    public List<Map<String, Object>> getAllLocations() {
        List<Location> locations = locationRepository.findAll();
        
        return locations.stream().map(loc -> {
            Map<String, Object> locMap = new HashMap<>();
            locMap.put("id", loc.getLocationId());
            locMap.put("name", loc.getName());
            locMap.put("longitude", loc.getLongitude());
            locMap.put("latitude", loc.getLatitude());
            locMap.put("rating", loc.getRating());
            locMap.put("category", loc.getCategory());
            locMap.put("description", loc.getDescription());
            locMap.put("address", loc.getAddress());
            
            // 如果有关联的全景图
            if (loc.getPanoramaId() != null) {
                panoramaRepository.findById(loc.getPanoramaId()).ifPresent(panorama -> {
                    Map<String, Object> panoramaMap = new HashMap<>();
                    panoramaMap.put("id", panorama.getPanoramaId());
                    panoramaMap.put("panorama_image", "/api/images/" + panorama.getPanoramaImageId());
                    panoramaMap.put("thumbnail", "/api/images/" + panorama.getThumbnailImageId());
                    panoramaMap.put("description", panorama.getDescription());
                    panoramaMap.put("shoot_time", panorama.getShootTime());
                    panoramaMap.put("longitude", panorama.getLongitude());
                    panoramaMap.put("latitude", panorama.getLatitude());
                    panoramaMap.put("status", panorama.getStatus().name());
                    
                    locMap.put("panorama", panoramaMap);
                    
                    // 获取预览图
                    List<PanoramaPreviewImages> previews = previewImagesRepository
                        .findByPanoramaIdOrderBySortOrderAsc(panorama.getPanoramaId());
                    List<String> previewUrls = previews.stream()
                        .map(p -> "/api/images/" + p.getPreviewImageId())
                        .collect(Collectors.toList());
                    locMap.put("preview_images", previewUrls);
                });
            }
            
            return locMap;
        }).collect(Collectors.toList());
    }
    
    public Map<String, Object> getLocationById(Integer locationId) {
        Location location = locationRepository.findById(locationId)
            .orElseThrow(() -> new RuntimeException("地点不存在"));
        
        Map<String, Object> locMap = new HashMap<>();
        locMap.put("id", location.getLocationId());
        locMap.put("name", location.getName());
        locMap.put("longitude", location.getLongitude());
        locMap.put("latitude", location.getLatitude());
        locMap.put("rating", location.getRating());
        locMap.put("category", location.getCategory());
        locMap.put("description", location.getDescription());
        locMap.put("address", location.getAddress());
        
        // 如果有关联的全景图
        if (location.getPanoramaId() != null) {
            panoramaRepository.findById(location.getPanoramaId()).ifPresent(panorama -> {
                Map<String, Object> panoramaMap = new HashMap<>();
                panoramaMap.put("id", panorama.getPanoramaId());
                panoramaMap.put("panorama_image", "/api/images/" + panorama.getPanoramaImageId());
                panoramaMap.put("thumbnail", "/api/images/" + panorama.getThumbnailImageId());
                panoramaMap.put("description", panorama.getDescription());
                panoramaMap.put("shoot_time", panorama.getShootTime());
                panoramaMap.put("longitude", panorama.getLongitude());
                panoramaMap.put("latitude", panorama.getLatitude());
                panoramaMap.put("status", panorama.getStatus().name());
                
                locMap.put("panorama", panoramaMap);
                
                // 获取预览图
                List<PanoramaPreviewImages> previews = previewImagesRepository
                    .findByPanoramaIdOrderBySortOrderAsc(panorama.getPanoramaId());
                List<String> previewUrls = previews.stream()
                    .map(p -> "/api/images/" + p.getPreviewImageId())
                    .collect(Collectors.toList());
                locMap.put("preview_images", previewUrls);
            });
        }
        
        return locMap;
    }
    
    @Transactional
    public Location createLocation(LocationCreateRequest request) {
        // 检查地点名称是否已存在
        if (locationRepository.existsByNameIgnoreCase(request.getName())) {
            throw new RuntimeException("地点名称已存在");
        }
        
        Location location = new Location();
        location.setName(request.getName());
        location.setLongitude(request.getLongitude());
        location.setLatitude(request.getLatitude());
        location.setRating(request.getRating() != null ? request.getRating() : 0.0f);
        location.setCategory(request.getCategory());
        location.setDescription(request.getDescription());
        location.setAddress(request.getAddress());
        location.setPanoramaId(request.getPanoramaId());
        
        return locationRepository.save(location);
    }
    
    @Transactional
    public Location updateLocation(Integer locationId, LocationCreateRequest request) {
        Location location = locationRepository.findById(locationId)
            .orElseThrow(() -> new RuntimeException("地点不存在"));
        
        // 检查名称是否与其他地点重复
        if (!location.getName().equals(request.getName()) && 
            locationRepository.existsByNameIgnoreCase(request.getName())) {
            throw new RuntimeException("地点名称已存在");
        }
        
        location.setName(request.getName());
        location.setLongitude(request.getLongitude());
        location.setLatitude(request.getLatitude());
        location.setRating(request.getRating() != null ? request.getRating() : location.getRating());
        location.setCategory(request.getCategory());
        location.setDescription(request.getDescription());
        location.setAddress(request.getAddress());
        location.setPanoramaId(request.getPanoramaId());
        
        return locationRepository.save(location);
    }
    
    @Transactional
    public void deleteLocation(Integer locationId) {
        Location location = locationRepository.findById(locationId)
            .orElseThrow(() -> new RuntimeException("地点不存在"));
        
        // 如果有全景图关联,删除预览图关联
        if (location.getPanoramaId() != null) {
            previewImagesRepository.deleteByPanoramaId(location.getPanoramaId());
        }
        
        locationRepository.delete(location);
    }
    
    /**
     * 为地点关联全景图
     */
    @Transactional
    public Map<String, Object> attachPanoramaToLocation(Integer locationId, Integer panoramaId, List<Integer> previewImageIds) {
        Location location = locationRepository.findById(locationId)
            .orElseThrow(() -> new RuntimeException("地点不存在"));
        
        if (location.getPanoramaId() != null) {
            throw new RuntimeException("该地点已有关联的全景图");
        }
        
        Panorama panorama = panoramaRepository.findById(panoramaId)
            .orElseThrow(() -> new RuntimeException("全景图不存在"));
        
        // 检查全景图是否已被其他地点使用
        if (locationRepository.existsByPanoramaId(panoramaId)) {
            throw new RuntimeException("该全景图已被其他地点使用");
        }
        
        // 关联全景图
        location.setPanoramaId(panoramaId);
        locationRepository.save(location);
        
        // 添加预览图
        int addedCount = 0;
        if (previewImageIds != null && !previewImageIds.isEmpty()) {
            for (int i = 0; i < previewImageIds.size(); i++) {
                PanoramaPreviewImages preview = new PanoramaPreviewImages();
                preview.setPanoramaId(panoramaId);
                preview.setPreviewImageId(previewImageIds.get(i));
                preview.setSortOrder(i + 1);
                previewImagesRepository.save(preview);
                addedCount++;
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("location_id", locationId);
        result.put("panorama_id", panoramaId);
        result.put("preview_count", addedCount);
        
        return result;
    }
    
    /**
     * 解除地点与全景图的关联
     */
    @Transactional
    public Map<String, Object> detachPanoramaFromLocation(Integer locationId) {
        Location location = locationRepository.findById(locationId)
            .orElseThrow(() -> new RuntimeException("地点不存在"));
        
        if (location.getPanoramaId() == null) {
            throw new RuntimeException("该地点没有关联的全景图");
        }
        
        Integer panoramaId = location.getPanoramaId();
        
        // 删除预览图关联
        previewImagesRepository.deleteByPanoramaId(panoramaId);
        
        // 解除关联
        location.setPanoramaId(null);
        locationRepository.save(location);
        
        Map<String, Object> result = new HashMap<>();
        result.put("location_id", locationId);
        result.put("panorama_id", panoramaId);
        
        return result;
    }
    
    /**
     * 检查地点删除的影响
     */
    public Map<String, Object> checkLocationDeletion(Integer locationId) {
        Location location = locationRepository.findById(locationId)
            .orElseThrow(() -> new RuntimeException("地点不存在"));
        
        Map<String, Object> locationInfo = new HashMap<>();
        locationInfo.put("id", location.getLocationId());
        locationInfo.put("name", location.getName());
        locationInfo.put("created_at", location.getCreatedAt());
        
        Map<String, Object> affectedData = new HashMap<>();
        affectedData.put("has_panorama", location.getPanoramaId() != null);
        affectedData.put("panorama_id", location.getPanoramaId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("location", locationInfo);
        result.put("affected_data", affectedData);
        result.put("warning", location.getPanoramaId() != null);
        result.put("message", "删除此地点将解除与全景图的关联，但不会删除全景图本身。");
        
        return result;
    }
}
