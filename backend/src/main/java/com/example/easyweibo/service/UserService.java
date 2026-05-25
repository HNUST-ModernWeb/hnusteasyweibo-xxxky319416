
package com.example.easyweibo.service;

import com.example.easyweibo.dto.UserLoginRequest;
import com.example.easyweibo.dto.UserRegisterRequest;
import com.example.easyweibo.dto.UserResponse;
import com.example.easyweibo.entity.User;
import com.example.easyweibo.exception.BusinessException;
import com.example.easyweibo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    
    // 模拟会话存储
    private final Map<String, User> sessionStore = new HashMap<>();

    @Transactional
    public UserResponse register(UserRegisterRequest request) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException(400, "用户名已存在");
        }
        
        // 检查邮箱是否已存在
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException(400, "邮箱已被注册");
        }
        
        // 创建用户
        User user = User.builder()
                .username(request.getUsername())
                .password(request.getPassword()) // 实际项目中应加密存储
                .email(request.getEmail())
                .role(0)
                .enabled(true)
                .createdAt(LocalDateTime.now())
                .build();
        
        User savedUser = userRepository.save(user);
        log.info("用户注册成功: {}", savedUser.getUsername());
        
        return UserResponse.fromEntity(savedUser);
    }

    public Map<String, Object> login(UserLoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException(400, "用户名或密码错误"));
        
        // 验证密码
        if (!user.getPassword().equals(request.getPassword())) {
            throw new BusinessException(400, "用户名或密码错误");
        }
        
        // 检查用户是否禁用
        if (!user.getEnabled()) {
            throw new BusinessException(400, "用户已被禁用");
        }
        
        // 生成会话ID
        String sessionId = "session_" + System.currentTimeMillis() + "_" + user.getId();
        sessionStore.put(sessionId, user);
        
        Map<String, Object> result = new HashMap<>();
        result.put("sessionId", sessionId);
        result.put("user", UserResponse.fromEntity(user));
        
        log.info("用户登录成功: {}", user.getUsername());
        return result;
    }

    public void logout(String sessionId) {
        sessionStore.remove(sessionId);
        log.info("用户退出登录: sessionId={}", sessionId);
    }

    public User getCurrentUser(String sessionId) {
        User user = sessionStore.get(sessionId);
        if (user == null) {
            throw new BusinessException(401, "未登录或会话已过期");
        }
        return user;
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));
        return UserResponse.fromEntity(user);
    }

    @Transactional
    public UserResponse updateUser(Long id, String bio, String avatar) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));
        
        if (bio != null) {
            user.setBio(bio);
        }
        if (avatar != null) {
            user.setAvatar(avatar);
        }
        user.setUpdatedAt(LocalDateTime.now());
        
        User updatedUser = userRepository.save(user);
        return UserResponse.fromEntity(updatedUser);
    }
}