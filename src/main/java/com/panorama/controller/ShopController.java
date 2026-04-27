package com.panorama.controller;

import com.panorama.common.BaseResponse;
import com.panorama.common.PageResult;
import com.panorama.service.ShopService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ShopController {
    
    private final ShopService shopService;
    
    /**
     * 获取商铺列表
     */
    @GetMapping("/shop/list")
    public BaseResponse<PageResult<Map<String, Object>>> getShopList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        try {
            PageResult<Map<String, Object>> result = shopService.getShopList(keyword, page, pageSize);
            return BaseResponse.success(result);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取商铺列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建商铺
     */
    @PostMapping("/shop")
    public BaseResponse<Map<String, Object>> createShop(@RequestBody Map<String, Object> requestData) {
        try {
            shopService.createShop(requestData);
            return BaseResponse.success("商铺创建成功，等待审核", null);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取商铺详情
     */
    @GetMapping("/shop/{shopId}")
    public BaseResponse<Map<String, Object>> getShopDetail(@PathVariable Integer shopId) {
        try {
            Map<String, Object> shop = shopService.getShopDetail(shopId);
            return BaseResponse.success(shop);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 更新商铺信息
     */
    @PutMapping("/shop/{shopId}")
    public BaseResponse<Void> updateShop(
            @PathVariable Integer shopId,
            @RequestBody Map<String, Object> updateData) {
        try {
            shopService.updateShop(shopId, updateData);
            return BaseResponse.success("商铺更新成功", null);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 删除商铺
     */
    @DeleteMapping("/shop/{shopId}")
    public BaseResponse<Void> deleteShop(@PathVariable Integer shopId) {
        try {
            shopService.deleteShop(shopId);
            return BaseResponse.success("商铺删除成功", null);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 更新商铺状态
     */
    @PutMapping("/shop/{shopId}/status")
    public BaseResponse<Void> updateShopStatus(
            @PathVariable Integer shopId,
            @RequestBody Map<String, Object> requestData) {
        try {
            Boolean status = (Boolean) requestData.get("status");
            shopService.updateShopStatus(shopId, status);
            return BaseResponse.success("状态更新成功", null);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
}
