
package com.example.easyweibo.controller;

import com.example.easyweibo.dto.ApiResponse;
import com.example.easyweibo.dto.CommentCreateRequest;
import com.example.easyweibo.dto.CommentResponse;
import com.example.easyweibo.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping("/weibo/{weiboId}")
    public ResponseEntity<ApiResponse<CommentResponse>> createComment(
            @RequestHeader("Session-Id") String sessionId,
            @PathVariable Long weiboId,
            @Valid @RequestBody CommentCreateRequest request) {
        CommentResponse response = commentService.createComment(sessionId, weiboId, request);
        return ResponseEntity.ok(ApiResponse.success("评论成功", response));
    }

    @GetMapping("/weibo/{weiboId}")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getCommentsByWeiboId(
            @PathVariable Long weiboId) {
        List<CommentResponse> response = commentService.getCommentsByWeiboId(weiboId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @RequestHeader("Session-Id") String sessionId,
            @PathVariable Long id) {
        commentService.deleteComment(sessionId, id);
        return ResponseEntity.ok(ApiResponse.success("删除成功", null));
    }
}