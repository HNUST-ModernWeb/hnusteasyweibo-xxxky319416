
package com.example.easyweibo.controller;

import com.example.easyweibo.dto.ApiResponse;
import com.example.easyweibo.service.LikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/likes")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    @PostMapping("/weibo/{weiboId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleLike(
            @RequestHeader("Session-Id") String sessionId,
            @PathVariable Long weiboId) {
        Map<String, Object> response = likeService.toggleLike(sessionId, weiboId);
        boolean liked = (Boolean) response.get("liked");
        String message = liked ? "点赞成功" : "取消点赞成功";
        return ResponseEntity.ok(ApiResponse.success(message, response));
    }

    @GetMapping("/weibo/{weiboId}")
    public ResponseEntity<ApiResponse<Boolean>> isLiked(
            @RequestHeader(value = "Session-Id", required = false) String sessionId,
            @PathVariable Long weiboId) {
        boolean liked = likeService.isLiked(sessionId, weiboId);
        return ResponseEntity.ok(ApiResponse.success(liked));
    }
}