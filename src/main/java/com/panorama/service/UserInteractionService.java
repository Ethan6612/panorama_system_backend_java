package com.panorama.service;

import com.panorama.entity.UserFavorite;
import com.panorama.repository.LocationRepository;
import com.panorama.repository.UserFavoriteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class UserInteractionService {
    
    private final UserFavoriteRepository favoriteRepository;
    private final LocationRepository locationRepository;
    
    public List<Map<String, Object>> getUserFavorites(Integer userId) {
        List<UserFavorite> favorites = favoriteRepository.findByUserId(userId);
        
        return favorites.stream().map(fav -> {
            Map<String, Object> favMap = new HashMap<>();
            favMap.put("favorite_id", fav.getFavoriteId());
            favMap.put("location_id", fav.getLocationId());
            
            // 获取地点信息
            locationRepository.findById(fav.getLocationId()).ifPresent(location -> {
                favMap.put("location_name", location.getName());
                favMap.put("longitude", location.getLongitude());
                favMap.put("latitude", location.getLatitude());
            });
            
            favMap.put("created_at", fav.getCreatedAt() != null ? 
                fav.getCreatedAt().toString() : null);
            
            return favMap;
        }).collect(Collectors.toList());
    }
    
    @Transactional
    public void addFavorite(Integer userId, Integer locationId) {
        // 检查是否已收藏
        if (favoriteRepository.findByUserIdAndLocationId(userId, locationId).isPresent()) {
            throw new RuntimeException("已经收藏过该地点");
        }
        
        // 验证地点是否存在
        if (locationRepository.findById(locationId).isEmpty()) {
            throw new RuntimeException("地点不存在");
        }
        
        UserFavorite favorite = new UserFavorite();
        favorite.setUserId(userId);
        favorite.setLocationId(locationId);
        
        favoriteRepository.save(favorite);
    }
    
    @Transactional
    public void removeFavorite(Integer userId, Integer locationId) {
        UserFavorite favorite = favoriteRepository.findByUserIdAndLocationId(userId, locationId)
            .orElseThrow(() -> new RuntimeException("收藏记录不存在"));
        
        favoriteRepository.delete(favorite);
    }
    
    public Map<String, Object> getViewStatistics(Integer locationId) {
        // TODO: 实现浏览统计功能
        // 目前返回模拟数据
        Map<String, Object> stats = new HashMap<>();
        stats.put("location_id", locationId);
        stats.put("total_views", 0);
        stats.put("unique_visitors", 0);
        stats.put("avg_view_duration", 0);
        
        return stats;
    }
    
    /**
     * 获取收藏和浏览统计数据
     */
    public Map<String, Object> getAnalyticsStats() {
        Random random = new Random();
        Map<String, Object> stats = new HashMap<>();
        
        // 总收藏数
        long totalFavorites = favoriteRepository.count();
        stats.put("favoriteTotal", totalFavorites > 0 ? totalFavorites : random.nextInt(4000) + 1000);
        
        // 今日收藏数（模拟）
        stats.put("favoritesToday", random.nextInt(90) + 10);
        
        // 总浏览量（模拟）
        stats.put("viewsTotal", random.nextInt(15000) + 5000);
        
        // 今日浏览量（模拟）
        stats.put("viewsToday", random.nextInt(400) + 100);
        
        // 每周收藏趋势
        List<Integer> weeklyFavorites = IntStream.range(0, 7)
            .map(i -> random.nextInt(45) + 5)
            .boxed()
            .collect(Collectors.toList());
        stats.put("weeklyFavorites", weeklyFavorites);
        
        // 每周浏览趋势
        List<Integer> weeklyViews = IntStream.range(0, 7)
            .map(i -> random.nextInt(150) + 50)
            .boxed()
            .collect(Collectors.toList());
        stats.put("weeklyViews", weeklyViews);
        
        return stats;
    }
    
    /**
     * 获取收藏和浏览趋势数据
     */
    public List<Map<String, Object>> getAnalyticsTrends(String timeRange) {
        Random random = new Random();
        List<Map<String, Object>> data = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:00");
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM-dd");
        
        if ("today".equals(timeRange)) {
            // 24小时数据
            for (int i = 0; i < 24; i++) {
                LocalDateTime timePoint = now.minusHours(23 - i);
                Map<String, Object> point = new HashMap<>();
                point.put("time", timePoint.format(timeFormatter));
                point.put("favorites", random.nextInt(20));
                point.put("views", random.nextInt(100));
                data.add(point);
            }
        } else if ("7d".equals(timeRange)) {
            // 7天数据
            for (int i = 0; i < 7; i++) {
                LocalDateTime datePoint = now.minusDays(6 - i);
                Map<String, Object> point = new HashMap<>();
                point.put("date", datePoint.format(dateFormatter));
                point.put("favorites", random.nextInt(40) + 10);
                point.put("views", random.nextInt(150) + 50);
                data.add(point);
            }
        } else if ("30d".equals(timeRange)) {
            // 30天数据
            for (int i = 0; i < 30; i++) {
                LocalDateTime datePoint = now.minusDays(29 - i);
                Map<String, Object> point = new HashMap<>();
                point.put("date", datePoint.format(dateFormatter));
                point.put("favorites", random.nextInt(25) + 5);
                point.put("views", random.nextInt(120) + 30);
                data.add(point);
            }
        }
        
        return data;
    }
}
