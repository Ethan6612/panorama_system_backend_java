package com.panorama.controller;

import com.panorama.common.BaseResponse;
import com.panorama.service.ShopService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/shop-audit")
@RequiredArgsConstructor
public class ShopAuditController {
    
    private final ShopService shopService;
    
    /**
     * 获取商铺审核列表
     */
    @GetMapping("/list")
    public BaseResponse<Map<String, Object>> getShopAuditList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        try {
            Map<String, Object> result = shopService.getShopAuditList(keyword, status, page, pageSize);
            return BaseResponse.success(result);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取店铺审核列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 审核单个店铺
     */
    @PostMapping("/{shopId}/audit")
    public BaseResponse<Map<String, Object>> auditShop(
            @PathVariable Integer shopId,
            @RequestBody Map<String, Object> requestData,
            @RequestParam(defaultValue = "admin") String operator) {
        try {
            String action = (String) requestData.get("action");
            String remark = requestData.get("remark") != null ? (String) requestData.get("remark") : "";
            
            Map<String, Object> result = shopService.auditShop(shopId, action, remark, operator);
            return BaseResponse.success((String) result.get("message"), result);
        } catch (Exception e) {
            String errorMsg = e.getMessage() != null ? e.getMessage() : "审核操作失败";
            return BaseResponse.error("400", errorMsg);
        }
    }
    
    /**
     * 批量审核店铺
     */
    @PostMapping("/batch-audit")
    public BaseResponse<Map<String, Object>> batchAuditShop(
            @RequestBody Map<String, Object> requestData,
            @RequestParam(defaultValue = "admin") String operator) {
        try {
            @SuppressWarnings("unchecked")
            List<Integer> shopIds = (List<Integer>) requestData.get("shopIds");
            String action = (String) requestData.get("action");
            
            Map<String, Object> result = shopService.batchAuditShop(shopIds, action, operator);
            return BaseResponse.success((String) result.get("message"), result);
        } catch (Exception e) {
            String errorMsg = e.getMessage() != null ? e.getMessage() : "批量审核失败";
            return BaseResponse.error("400", errorMsg);
        }
    }
}
