package com.panorama.controller;

import com.panorama.common.BaseResponse;
import com.panorama.dto.LoginRequest;
import com.panorama.dto.UserCreateRequest;
import com.panorama.dto.UserPermissionRequest;
import com.panorama.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    /**
     * 用户登录
     */
    @PostMapping("/login")
    public BaseResponse<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        try {
            Map<String, Object> result = userService.login(request.getUsername(), request.getPassword());
            return BaseResponse.success("登录成功", result);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public BaseResponse<Void> logout() {
        try {
            userService.logout();
            return BaseResponse.success("退出成功", null);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取用户列表
     */
    @GetMapping("/list")
    public BaseResponse<Map<String, Object>> getUserList(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            Map<String, Object> result = userService.getUserList(role, keyword, page, pageSize);
            return BaseResponse.success(result);
        } catch (Exception e) {
            return BaseResponse.error("500", "获取用户列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建用户
     */
    @PostMapping("")
    public BaseResponse<Map<String, Object>> createUser(@Valid @RequestBody UserCreateRequest request) {
        try {
            Map<String, Object> userData = new java.util.HashMap<>();
            userData.put("username", request.getUsername());
            userData.put("password", request.getPassword());
            userData.put("email", request.getEmail());
            userData.put("phone", request.getPhone());
            userData.put("role", request.getRole());
            
            Map<String, Object> result = userService.createUser(userData);
            return BaseResponse.success(result);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取用户详情
     */
    @GetMapping("/{userId}")
    public BaseResponse<Map<String, Object>> getUserDetail(@PathVariable Integer userId) {
        try {
            Map<String, Object> user = userService.getUserDetail(userId);
            return BaseResponse.success(user);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 更新用户信息
     */
    @PutMapping("/{userId}")
    public BaseResponse<Void> updateUser(
            @PathVariable Integer userId,
            @RequestBody Map<String, Object> updateData) {
        try {
            userService.updateUser(userId, updateData);
            return BaseResponse.success("用户更新成功", null);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 删除用户
     */
    @DeleteMapping("/{userId}")
    public BaseResponse<Void> deleteUser(@PathVariable Integer userId) {
        try {
            userService.deleteUser(userId);
            return BaseResponse.success("用户删除成功", null);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
    
    /**
     * 设置用户权限
     */
    @PutMapping("/{userId}/permission")
    public BaseResponse<Void> setUserPermission(
            @PathVariable Integer userId,
            @Valid @RequestBody UserPermissionRequest request) {
        try {
            userService.setUserPermission(userId, request.getRole());
            return BaseResponse.success("权限设置成功", null);
        } catch (Exception e) {
            return BaseResponse.error(e.getMessage());
        }
    }
}
