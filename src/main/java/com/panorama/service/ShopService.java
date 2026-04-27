package com.panorama.service;

import com.panorama.common.PageResult;
import com.panorama.entity.Shop;
import com.panorama.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShopService {
    
    private final ShopRepository shopRepository;
    
    public PageResult<Map<String, Object>> getShopList(String keyword, int page, int pageSize) {
        Pageable pageable = PageRequest.of(page - 1, pageSize);
        Page<Shop> shopPage;
        
        if (keyword != null && !keyword.isEmpty()) {
            // 简单实现:实际应该使用Specification或QueryDSL
            shopPage = shopRepository.findAll(pageable);
        } else {
            shopPage = shopRepository.findApprovedShops(pageable);
        }
        
        List<Map<String, Object>> shopList = shopPage.getContent().stream().map(shop -> {
            Map<String, Object> shopMap = new HashMap<>();
            shopMap.put("id", shop.getShopId());
            shopMap.put("username", shop.getUsername());
            shopMap.put("email", shop.getEmail());
            shopMap.put("province", shop.getProvince());
            shopMap.put("city", shop.getCity());
            shopMap.put("district", shop.getDistrict());
            shopMap.put("size", shop.getSize());
            shopMap.put("role", shop.getRole().name().toLowerCase());
            shopMap.put("roleText", getRoleText(shop.getRole()));
            shopMap.put("status", shop.getStatus());
            shopMap.put("audit_status", shop.getAuditStatus());
            shopMap.put("lastLoginTime", shop.getLastLoginTime() != null ? 
                shop.getLastLoginTime().toString() : "从未更新");
            
            return shopMap;
        }).collect(Collectors.toList());
        
        PageResult<Map<String, Object>> result = new PageResult<>();
        result.setList(shopList);
        result.setTotal(shopPage.getTotalElements());
        result.setPage(page);
        result.setPageSize(pageSize);
        
        return result;
    }
    
    @Transactional
    public Shop createShop(Map<String, Object> requestData) {
        String username = (String) requestData.get("username");
        
        if (shopRepository.existsByUsername(username)) {
            throw new RuntimeException("商铺名已存在");
        }
        
        Shop shop = new Shop();
        shop.setUsername(username);
        shop.setEmail((String) requestData.get("email"));
        shop.setProvince((String) requestData.get("province"));
        shop.setCity((String) requestData.get("city"));
        shop.setDistrict((String) requestData.get("district"));
        shop.setSize((String) requestData.getOrDefault("size", "small"));
        
        String role = (String) requestData.getOrDefault("role", "admin");
        shop.setRole(Shop.UserRole.valueOf(role.toUpperCase()));
        
        shop.setStatus(true);
        shop.setAuditStatus("pending");
        shop.setLastLoginTime(LocalDateTime.now());
        
        return shopRepository.save(shop);
    }
    
    @Transactional
    public void auditShop(Integer shopId, String action, String remark) {
        Shop shop = shopRepository.findById(shopId)
            .orElseThrow(() -> new RuntimeException("店铺不存在"));
        
        if (!"approve".equals(action) && !"reject".equals(action)) {
            throw new RuntimeException("无效的操作类型");
        }
        
        String newStatus = "approve".equals(action) ? "approved" : "rejected";
        shop.setAuditStatus(newStatus);
        shop.setUpdatedAt(LocalDateTime.now());
        
        shopRepository.save(shop);
    }
    
    @Transactional
    public void batchAuditShops(List<Integer> shopIds, String action) {
        String newStatus = "approve".equals(action) ? "approved" : "rejected";
        
        for (Integer shopId : shopIds) {
            shopRepository.findById(shopId).ifPresent(shop -> {
                shop.setAuditStatus(newStatus);
                shop.setUpdatedAt(LocalDateTime.now());
                shopRepository.save(shop);
            });
        }
    }
    
    private String getRoleText(Shop.UserRole role) {
        return switch (role) {
            case ADMIN -> "饭店";
            case ADVANCED -> "商超";
            case USER -> "酒店";
        };
    }
    
    public Map<String, Object> getShopDetail(Integer shopId) {
        Shop shop = shopRepository.findById(shopId)
            .orElseThrow(() -> new RuntimeException("商铺不存在"));
        
        return convertShopToMap(shop);
    }
    
    private Map<String, Object> convertShopToMap(Shop shop) {
        Map<String, Object> result = new HashMap<>();
        result.put("id", shop.getShopId());
        result.put("username", shop.getUsername());
        result.put("email", shop.getEmail());
        result.put("province", shop.getProvince());
        result.put("city", shop.getCity());
        result.put("district", shop.getDistrict());
        result.put("size", shop.getSize());
        result.put("role", shop.getRole().name().toLowerCase());
        result.put("status", shop.getStatus());
        result.put("audit_status", shop.getAuditStatus());
        result.put("last_login_time", shop.getLastLoginTime());
        result.put("created_at", shop.getCreatedAt() != null ? 
            shop.getCreatedAt().toString() : null);
        result.put("updated_at", shop.getUpdatedAt() != null ? 
            shop.getUpdatedAt().toString() : null);
        
        return result;
    }
    
    @Transactional
    public void updateShop(Integer shopId, Map<String, Object> updateData) {
        Shop shop = shopRepository.findById(shopId)
            .orElseThrow(() -> new RuntimeException("商铺不存在"));
        
        if (updateData.containsKey("email")) {
            shop.setEmail((String) updateData.get("email"));
        }
        if (updateData.containsKey("province")) {
            shop.setProvince((String) updateData.get("province"));
        }
        if (updateData.containsKey("city")) {
            shop.setCity((String) updateData.get("city"));
        }
        if (updateData.containsKey("district")) {
            shop.setDistrict((String) updateData.get("district"));
        }
        if (updateData.containsKey("size")) {
            shop.setSize((String) updateData.get("size"));
        }
        
        shop.setUpdatedAt(LocalDateTime.now());
        shopRepository.save(shop);
    }
    
    @Transactional
    public void deleteShop(Integer shopId) {
        Shop shop = shopRepository.findById(shopId)
            .orElseThrow(() -> new RuntimeException("商铺不存在"));
        
        // TODO: 检查是否有依赖数据
        
        shopRepository.delete(shop);
    }
    
    @Transactional
    public void updateShopStatus(Integer shopId, Boolean status) {
        Shop shop = shopRepository.findById(shopId)
            .orElseThrow(() -> new RuntimeException("商铺不存在"));
        
        shop.setStatus(status);
        shop.setUpdatedAt(LocalDateTime.now());
        shopRepository.save(shop);
    }
    
    /**
     * 获取商铺审核列表（含统计信息）
     */
    public Map<String, Object> getShopAuditList(String keyword, String status, int page, int pageSize) {
        Pageable pageable = PageRequest.of(page - 1, pageSize);
        Page<Shop> shopPage;
        
        // 根据状态过滤
        if (status != null && !status.isEmpty()) {
            if ("pending".equals(status)) {
                shopPage = shopRepository.findPendingShops(keyword, pageable);
            } else {
                shopPage = shopRepository.findByAuditStatus(keyword, status, pageable);
            }
        } else {
            shopPage = shopRepository.findAllWithKeyword(keyword, pageable);
        }
        
        List<Map<String, Object>> shopList = shopPage.getContent().stream().map(shop -> {
            Map<String, Object> shopMap = new HashMap<>();
            shopMap.put("id", shop.getShopId());
            shopMap.put("username", shop.getUsername());
            shopMap.put("email", shop.getEmail());
            shopMap.put("province", shop.getProvince());
            shopMap.put("city", shop.getCity());
            shopMap.put("district", shop.getDistrict());
            shopMap.put("size", shop.getSize());
            shopMap.put("role", shop.getRole().name().toLowerCase());
            shopMap.put("auditStatus", shop.getAuditStatus() != null ? shop.getAuditStatus() : "pending");
            shopMap.put("creatorName", "系统管理员"); // TODO: 从创建者获取
            shopMap.put("createdAt", shop.getCreatedAt() != null ? 
                shop.getCreatedAt().toString() : null);
            shopMap.put("updatedAt", shop.getUpdatedAt() != null ? 
                shop.getUpdatedAt().toString() : null);
            return shopMap;
        }).collect(Collectors.toList());
        
        // 获取统计数据
        Map<String, Object> stats = getShopAuditStats();
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", shopList);
        result.put("total", shopPage.getTotalElements());
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("stats", stats);
        
        return result;
    }
    
    /**
     * 获取商铺审核统计数据
     */
    private Map<String, Object> getShopAuditStats() {
        long pendingCount = shopRepository.countByAuditStatus("pending");
        long approvedCount = shopRepository.countByAuditStatus("approved");
        long rejectedCount = shopRepository.countByAuditStatus("rejected");
        long totalCount = shopRepository.count();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("pendingCount", pendingCount);
        stats.put("approvedCount", approvedCount);
        stats.put("rejectedCount", rejectedCount);
        stats.put("totalCount", totalCount);
        
        return stats;
    }
    
    /**
     * 审核单个店铺
     */
    @Transactional
    public Map<String, Object> auditShop(Integer shopId, String action, String remark, String operator) {
        Shop shop = shopRepository.findById(shopId)
            .orElseThrow(() -> new RuntimeException("店铺不存在"));
        
        if (!"approve".equals(action) && !"reject".equals(action)) {
            throw new RuntimeException("无效的操作类型");
        }
        
        String newStatus = "approve".equals(action) ? "approved" : "rejected";
        shop.setAuditStatus(newStatus);
        shop.setUpdatedAt(LocalDateTime.now());
        shopRepository.save(shop);
        
        // TODO: 记录操作日志
        
        Map<String, Object> result = new HashMap<>();
        result.put("message", "店铺审核" + ("approve".equals(action) ? "通过" : "拒绝") + "成功");
        result.put("id", shopId);
        result.put("auditStatus", newStatus);
        
        return result;
    }
    
    /**
     * 批量审核店铺
     */
    @Transactional
    public Map<String, Object> batchAuditShop(List<Integer> shopIds, String action, String operator) {
        if (shopIds == null || shopIds.isEmpty()) {
            throw new RuntimeException("请选择要操作的店铺");
        }
        
        if (!"approve".equals(action) && !"reject".equals(action)) {
            throw new RuntimeException("无效的操作类型");
        }
        
        String newStatus = "approve".equals(action) ? "approved" : "rejected";
        int successCount = 0;
        List<Integer> failedIds = new ArrayList<>();
        
        for (Integer shopId : shopIds) {
            try {
                Optional<Shop> shopOpt = shopRepository.findById(shopId);
                if (shopOpt.isPresent()) {
                    Shop shop = shopOpt.get();
                    shop.setAuditStatus(newStatus);
                    shop.setUpdatedAt(LocalDateTime.now());
                    shopRepository.save(shop);
                    successCount++;
                    
                    // TODO: 记录操作日志
                } else {
                    failedIds.add(shopId);
                }
            } catch (Exception e) {
                failedIds.add(shopId);
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("message", "批量审核完成，成功: " + successCount + "，失败: " + failedIds.size());
        result.put("successCount", successCount);
        result.put("failedIds", failedIds);
        
        return result;
    }
}
