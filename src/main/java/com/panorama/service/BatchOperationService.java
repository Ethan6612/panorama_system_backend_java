package com.panorama.service;

import com.panorama.entity.Location;
import com.panorama.entity.Panorama;
import com.panorama.repository.LocationRepository;
import com.panorama.repository.PanoramaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BatchOperationService {
    
    private final LocationRepository locationRepository;
    private final PanoramaRepository panoramaRepository;
    
    @Transactional
    public Map<String, Object> batchDeleteLocations(List<Integer> locationIds) {
        List<Integer> successIds = new ArrayList<>();
        List<Map<String, Object>> failedItems = new ArrayList<>();
        
        for (Integer locationId : locationIds) {
            try {
                Location location = locationRepository.findById(locationId)
                    .orElseThrow(() -> new RuntimeException("地点不存在"));
                
                // TODO: 检查是否有依赖数据(全景图、商铺等)
                
                locationRepository.delete(location);
                successIds.add(locationId);
            } catch (Exception e) {
                Map<String, Object> failedItem = new HashMap<>();
                failedItem.put("id", locationId);
                failedItem.put("reason", e.getMessage());
                failedItems.add(failedItem);
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successIds.size());
        result.put("failedCount", failedItems.size());
        result.put("successIds", successIds);
        result.put("failedItems", failedItems);
        
        return result;
    }
    
    @Transactional
    public Map<String, Object> batchPublishPanoramas(List<Integer> panoramaIds) {
        List<Integer> successIds = new ArrayList<>();
        List<Map<String, Object>> failedItems = new ArrayList<>();
        
        for (Integer panoramaId : panoramaIds) {
            try {
                Panorama panorama = panoramaRepository.findById(panoramaId)
                    .orElseThrow(() -> new RuntimeException("全景图不存在"));
                
                panorama.setStatus(Panorama.Status.PUBLISHED);
                panoramaRepository.save(panorama);
                successIds.add(panoramaId);
            } catch (Exception e) {
                Map<String, Object> failedItem = new HashMap<>();
                failedItem.put("id", panoramaId);
                failedItem.put("reason", e.getMessage());
                failedItems.add(failedItem);
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successIds.size());
        result.put("failedCount", failedItems.size());
        result.put("successIds", successIds);
        result.put("failedItems", failedItems);
        
        return result;
    }
}
