
package com.example.easyweibo.controller;

import com.example.easyweibo.dto.ApiResponse;
import com.example.easyweibo.dto.WeiboCreateRequest;
import com.example.easyweibo.dto.WeiboResponse;
import com.example.easyweibo.service.WeiboService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/weibos")
@RequiredArgsConstructor
public class WeiboController {

    private final WeiboService weiboService;

    @PostMapping
    public ResponseEntity<ApiResponse<WeiboResponse>> createWeibo(
            @RequestHeader(value = "Session-Id", required = false) String sessionId,
            @Valid @RequestBody WeiboCreateRequest request) {
        WeiboResponse response = weiboService.createWeibo(sessionId, request);
        return ResponseEntity.ok(ApiResponse.success("发布成功", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<WeiboResponse>>> getWeiboList(
            @RequestHeader(value = "Session-Id", required = false) String sessionId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<WeiboResponse> response = weiboService.getWeiboList(sessionId, page, size);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WeiboResponse>> getWeiboById(
            @RequestHeader(value = "Session-Id", required = false) String sessionId,
            @PathVariable Long id) {
        WeiboResponse response = weiboService.getWeiboById(sessionId, id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<WeiboResponse>>> getWeiboByUserId(
            @RequestHeader(value = "Session-Id", required = false) String sessionId,
            @PathVariable Long userId) {
        List<WeiboResponse> response = weiboService.getWeiboByUserId(sessionId, userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<WeiboResponse>> updateWeibo(
            @RequestHeader("Session-Id") String sessionId,
            @PathVariable Long id,
            @Valid @RequestBody WeiboCreateRequest request) {
        WeiboResponse response = weiboService.updateWeibo(sessionId, id, request);
        return ResponseEntity.ok(ApiResponse.success("更新成功", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteWeibo(
            @RequestHeader("Session-Id") String sessionId,
            @PathVariable Long id) {
        weiboService.deleteWeibo(sessionId, id);
        return ResponseEntity.ok(ApiResponse.success("删除成功", null));
    }
}