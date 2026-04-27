package com.panorama.service;

import com.panorama.entity.GovernmentUser;
import com.panorama.repository.GovernmentUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GovernmentAuthService {
    
    private final GovernmentUserRepository governmentUserRepository;
    
    public Map<String, Object> login(String username, String password) {
        GovernmentUser user = governmentUserRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("用户名或密码错误"));
        
        // 简单密码验证(实际应使用BCrypt)
        if (!password.equals(user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 检查状态
        if (!user.getStatus()) {
            throw new RuntimeException("账户已被禁用");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getGovUserId());
        result.put("username", user.getUsername());
        result.put("email", user.getEmail());
        result.put("phone", user.getPhone());
        result.put("department", user.getDepartment());
        result.put("position", user.getPosition());
        result.put("role", user.getRole().name().toLowerCase());
        result.put("permissions", user.getPermissionsMap());
        result.put("token", "mock_token_" + user.getGovUserId()); // TODO: 实现JWT Token
        
        return result;
    }
    
    /**
     * 获取政府执法人员列表
     */
    public List<Map<String, Object>> getGovernmentUsers(String department, String role) {
        List<GovernmentUser> users = governmentUserRepository.findAll().stream()
            .filter(u -> u.getStatus()) // 只返回激活的用户
            .filter(u -> department == null || department.isEmpty() || department.equals(u.getDepartment()))
            .filter(u -> role == null || role.isEmpty() || role.equalsIgnoreCase(u.getRole().name()))
            .sorted(Comparator.comparing(GovernmentUser::getDepartment)
                .thenComparing(GovernmentUser::getUsername))
            .collect(Collectors.toList());
        
        return users.stream().map(user -> {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getGovUserId());
            userMap.put("username", user.getUsername());
            userMap.put("email", user.getEmail());
            userMap.put("phone", user.getPhone());
            userMap.put("department", user.getDepartment());
            userMap.put("position", user.getPosition());
            userMap.put("role", user.getRole().name().toLowerCase());
            userMap.put("assigned_tasks", 0); // TODO: 统计分配的任务数
            userMap.put("last_login", user.getLastLoginTime() != null ? 
                user.getLastLoginTime().toString() : null);
            return userMap;
        }).collect(Collectors.toList());
    }
}
