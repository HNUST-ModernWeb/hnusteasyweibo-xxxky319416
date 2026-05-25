
package com.example.easyweibo.controller;

import com.example.easyweibo.dto.ApiResponse;
import com.example.easyweibo.dto.UserLoginRequest;
import com.example.easyweibo.dto.UserRegisterRequest;
import com.example.easyweibo.dto.UserResponse;
import com.example.easyweibo.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody UserRegisterRequest request) {
        UserResponse response = userService.register(request);
        return ResponseEntity.ok(ApiResponse.success("注册成功", response));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(@Valid @RequestBody UserLoginRequest request) {
        Map<String, Object> response = userService.login(request);
        return ResponseEntity.ok(ApiResponse.success("登录成功", response));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestHeader("Session-Id") String sessionId) {
        userService.logout(sessionId);
        return ResponseEntity.ok(ApiResponse.success("退出成功", null));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUser(@PathVariable Long id) {
        UserResponse response = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @RequestParam(required = false) String bio,
            @RequestParam(required = false) String avatar) {
        UserResponse response = userService.updateUser(id, bio, avatar);
        return ResponseEntity.ok(ApiResponse.success("更新成功", response));
    }
}