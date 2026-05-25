
package com.example.easyweibo.service;

import com.example.easyweibo.dto.CommentCreateRequest;
import com.example.easyweibo.dto.CommentResponse;
import com.example.easyweibo.dto.UserResponse;
import com.example.easyweibo.entity.Comment;
import com.example.easyweibo.entity.User;
import com.example.easyweibo.entity.Weibo;
import com.example.easyweibo.exception.BusinessException;
import com.example.easyweibo.repository.CommentRepository;
import com.example.easyweibo.repository.WeiboRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final WeiboRepository weiboRepository;
    private final UserService userService;

    @Transactional
    public CommentResponse createComment(String sessionId, Long weiboId, CommentCreateRequest request) {
        User user = userService.getCurrentUser(sessionId);
        Weibo weibo = weiboRepository.findById(weiboId)
                .orElseThrow(() -> new BusinessException(404, "微博不存在"));
        
        if (weibo.getDeleted()) {
            throw new BusinessException(404, "微博不存在");
        }
        
        Comment comment = Comment.builder()
                .weibo(weibo)
                .user(user)
                .content(request.getContent())
                .deleted(false)
                .createdAt(LocalDateTime.now())
                .build();
        
        Comment savedComment = commentRepository.save(comment);
        
        // 更新微博评论数
        weibo.setComments((int) commentRepository.countByWeiboIdAndDeletedFalse(weiboId));
        weiboRepository.save(weibo);
        
        log.info("评论创建成功: weiboId={}, commentId={}", weiboId, savedComment.getId());
        
        return CommentResponse.fromEntity(savedComment, UserResponse.fromEntity(user));
    }

    public List<CommentResponse> getCommentsByWeiboId(Long weiboId) {
        Weibo weibo = weiboRepository.findById(weiboId)
                .orElseThrow(() -> new BusinessException(404, "微博不存在"));
        
        if (weibo.getDeleted()) {
            throw new BusinessException(404, "微博不存在");
        }
        
        List<Comment> comments = commentRepository.findByWeiboIdAndDeletedFalseOrderByCreatedAtDesc(weiboId);
        
        return comments.stream()
                .map(comment -> CommentResponse.fromEntity(comment, UserResponse.fromEntity(comment.getUser())))
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteComment(String sessionId, Long id) {
        User user = userService.getCurrentUser(sessionId);
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "评论不存在"));
        
        // 检查权限
        if (!comment.getUser().getId().equals(user.getId()) && user.getRole() != 1) {
            throw new BusinessException(403, "无权限删除此评论");
        }
        
        Long weiboId = comment.getWeibo().getId();
        comment.setDeleted(true);
        comment.setUpdatedAt(LocalDateTime.now());
        commentRepository.save(comment);
        
        // 更新微博评论数
        Weibo weibo = weiboRepository.findById(weiboId).orElse(null);
        if (weibo != null) {
            weibo.setComments((int) commentRepository.countByWeiboIdAndDeletedFalse(weiboId));
            weiboRepository.save(weibo);
        }
        
        log.info("评论删除成功: commentId={}", id);
    }
}