package com.panorama.service;

import com.panorama.entity.User;
import com.panorama.repository.UserRepository;
import com.panorama.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    
    public Map<String, Object> getUserList(String role, String keyword, int page, int pageSize) {
        Pageable pageable = PageRequest.of(page - 1, pageSize);
        Page<User> userPage;
        
        if (role != null && !role.isEmpty()) {
            userPage = userRepository.findByRole(User.Role.valueOf(role.toUpperCase()), pageable);
        } else if (keyword != null && !keyword.isEmpty()) {
            userPage = userRepository.findByUsernameContaining(keyword, pageable);
        } else {
            userPage = userRepository.findAll(pageable);
        }
        
        List<Map<String, Object>> userList = userPage.getContent().stream().map(user -> {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getUserId());
            userMap.put("user_id", user.getUserId());
            userMap.put("username", user.getUsername());
            userMap.put("email", user.getEmail());
            userMap.put("phone", user.getPhone());
            userMap.put("role", user.getRole().name().toLowerCase());
            userMap.put("roleText", getRoleText(user.getRole()));
            userMap.put("status", user.getStatus());
            userMap.put("lastLoginTime", user.getLastLoginTime() != null ? 
                user.getLastLoginTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "从未登录");
            userMap.put("created_at", user.getCreatedAt() != null ? 
                user.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
            return userMap;
        }).collect(Collectors.toList());
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", userList);
        result.put("total", userPage.getTotalElements());
        result.put("page", page);
        result.put("pageSize", pageSize);
        
        return result;
    }
    
    @Transactional
    public Map<String, Object> createUser(Map<String, Object> userData) {
        // 检查用户名是否已存在
        if (userRepository.findByUsername((String) userData.get("username")).isPresent()) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 检查邮箱是否已存在
        String email = (String) userData.get("email");
        if (email != null && !email.isEmpty() && userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("邮箱已被注册");
        }
        
        User user = new User();
        user.setUsername((String) userData.get("username"));
        user.setPassword((String) userData.get("password")); // TODO: 使用BCrypt加密
        user.setEmail((String) userData.get("email"));
        user.setPhone((String) userData.get("phone"));
        
        String roleStr = (String) userData.get("role");
        try {
            user.setRole(User.Role.valueOf(roleStr.toUpperCase()));
        } catch (Exception e) {
            throw new RuntimeException("无效的角色: " + roleStr);
        }
        
        User savedUser = userRepository.save(user);
        
        Map<String, Object> result = new HashMap<>();
        result.put("user_id", savedUser.getUserId());
        result.put("username", savedUser.getUsername());
        result.put("email", savedUser.getEmail());
        result.put("role", savedUser.getRole().name().toLowerCase());
        
        return result;
    }
    
    public Map<String, Object> getUserDetail(Integer userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        Map<String, Object> result = new HashMap<>();
        result.put("user_id", user.getUserId());
        result.put("username", user.getUsername());
        result.put("email", user.getEmail());
        result.put("phone", user.getPhone());
        result.put("role", user.getRole().name().toLowerCase());
        result.put("created_at", user.getCreatedAt() != null ? 
            user.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
        
        return result;
    }
    
    @Transactional
    public void updateUser(Integer userId, Map<String, Object> updateData) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        if (updateData.containsKey("email")) {
            user.setEmail((String) updateData.get("email"));
        }
        if (updateData.containsKey("phone")) {
            user.setPhone((String) updateData.get("phone"));
        }
        if (updateData.containsKey("role")) {
            String roleStr = (String) updateData.get("role");
            try {
                user.setRole(User.Role.valueOf(roleStr.toUpperCase()));
            } catch (Exception e) {
                throw new RuntimeException("无效的角色: " + roleStr);
            }
        }
        if (updateData.containsKey("status")) {
            user.setStatus((Boolean) updateData.get("status"));
        }
        
        userRepository.save(user);
    }
    
    @Transactional
    public void deleteUser(Integer userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        // 检查是否有依赖数据
        // TODO: 检查用户是否有关联的全景图、地点等
        
        userRepository.delete(user);
    }
    
    @Transactional
    public void setUserPermission(Integer userId, String role) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        try {
            user.setRole(User.Role.valueOf(role.toUpperCase()));
        } catch (Exception e) {
            throw new RuntimeException("无效的角色: " + role);
        }
        
        userRepository.save(user);
    }
    
    /**
     * 用户登录
     */
    public Map<String, Object> login(String username, String password) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("用户名或密码错误"));
        
        // TODO: 使用BCrypt验证密码
        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 生成JWT Token
        String token = jwtTokenProvider.generateToken(user.getUserId(), user.getUsername());
        
        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getUserId());
        result.put("username", user.getUsername());
        result.put("role", user.getRole().name().toLowerCase());
        result.put("token", token);
        
        return result;
    }
    
    /**
     * 用户登出（前端清除token即可，服务端无需额外操作）
     */
    public void logout() {
        // JWT是无状态的，服务端不需要额外处理
        // 如果需要实现token黑名单，可以在此处添加逻辑
    }
    
    /**
     * 获取角色文本描述
     */
    private String getRoleText(User.Role role) {
        return switch (role) {
            case ADMIN -> "管理员";
            case ADVANCED -> "高级用户";
            case USER -> "普通用户";
        };
    }
}
