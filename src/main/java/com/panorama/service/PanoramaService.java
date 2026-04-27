package com.panorama.service;

import com.panorama.entity.Location;
import com.panorama.entity.Panorama;
import com.panorama.entity.PanoramaPreviewImages;
import com.panorama.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PanoramaService {
    
    private final PanoramaRepository panoramaRepository;
    private final LocationRepository locationRepository;
    private final PanoramaPreviewImagesRepository previewImagesRepository;
    private final ImageStorageRepository imageStorageRepository;
    
    public List<Map<String, Object>> getAllPanoramas() {
        List<Panorama> panoramas = panoramaRepository.findAll();
        
        return panoramas.stream().map(panorama -> {
            Map<String, Object> panoMap = new HashMap<>();
            panoMap.put("id", panorama.getPanoramaId());
            panoMap.put("panoramaImage", "/api/images/" + panorama.getPanoramaImageId());
            panoMap.put("thumbnail", "/api/images/" + panorama.getThumbnailImageId());
            panoMap.put("description", panorama.getDescription());
            panoMap.put("timestamp", panorama.getShootTime() != null ? 
                panorama.getShootTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
            panoMap.put("longitude", panorama.getLongitude());
            panoMap.put("latitude", panorama.getLatitude());
            panoMap.put("status", panorama.getStatus().name().toLowerCase());
            
            // 查找关联的地点
            List<Location> locations = locationRepository.findAll().stream()
                .filter(loc -> loc.getPanoramaId() != null && loc.getPanoramaId().equals(panorama.getPanoramaId()))
                .collect(Collectors.toList());
            
            if (!locations.isEmpty()) {
                Location location = locations.get(0);
                panoMap.put("is_used", true);
                panoMap.put("location_id", location.getLocationId());
                panoMap.put("location_name", location.getName());
            } else {
                panoMap.put("is_used", false);
                panoMap.put("location_id", null);
                panoMap.put("location_name", null);
            }
            
            List<PanoramaPreviewImages> previews = previewImagesRepository
                .findByPanoramaIdOrderBySortOrderAsc(panorama.getPanoramaId());
            List<String> previewUrls = previews.stream()
                .map(p -> "/api/images/" + p.getPreviewImageId())
                .collect(Collectors.toList());
            panoMap.put("preview_images", previewUrls);
            
            return panoMap;
        }).collect(Collectors.toList());
    }
    
    public List<Map<String, Object>> getAvailablePanoramas() {
        List<Panorama> panoramas = panoramaRepository.findAll().stream()
            .filter(panorama -> locationRepository.findById(panorama.getPanoramaId()).isEmpty())
            .collect(Collectors.toList());
        
        return panoramas.stream().map(panorama -> {
            Map<String, Object> panoMap = new HashMap<>();
            panoMap.put("id", panorama.getPanoramaId());
            panoMap.put("panoramaImage", "/api/images/" + panorama.getPanoramaImageId());
            panoMap.put("thumbnail", "/api/images/" + panorama.getThumbnailImageId());
            panoMap.put("description", panorama.getDescription());
            panoMap.put("shootTime", panorama.getShootTime() != null ? 
                panorama.getShootTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
            panoMap.put("status", panorama.getStatus().name().toLowerCase());
            
            Long previewCount = (long) previewImagesRepository.findByPanoramaIdOrderBySortOrderAsc(panorama.getPanoramaId()).size();
            panoMap.put("previewCount", previewCount);
            
            panoMap.put("createdAt", panorama.getCreatedAt() != null ? 
                panorama.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
            
            return panoMap;
        }).collect(Collectors.toList());
    }
}
