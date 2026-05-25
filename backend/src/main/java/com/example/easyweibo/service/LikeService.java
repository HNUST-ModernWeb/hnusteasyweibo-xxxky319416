
package com.example.easyweibo.service;

import com.example.easyweibo.entity.Like;
import com.example.easyweibo.entity.User;
import com.example.easyweibo.entity.Weibo;
import com.example.easyweibo.exception.BusinessException;
import com.example.easyweibo.repository.LikeRepository;
import com.example.easyweibo.repository.WeiboRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class LikeService {

    private final LikeRepository likeRepository;
    private final WeiboRepository weiboRepository;
    private final UserService userService;

    @Transactional
    public Map<String, Object> toggleLike(String sessionId, Long weiboId) {
        User user = userService.getCurrentUser(sessionId);
        Weibo weibo = weiboRepository.findById(weiboId)
                .orElseThrow(() -> new BusinessException(404, "微博不存在"));
        
        if (weibo.getDeleted()) {
            throw new BusinessException(404, "微博不存在");
        }
        
        // 检查是否已点赞
        boolean exists = likeRepository.existsByUserIdAndWeiboId(user.getId(), weiboId);
        
        if (exists) {
            // 取消点赞
            Like like = likeRepository.findByUserIdAndWeiboId(user.getId(), weiboId).orElse(null);
            if (like != null) {
                likeRepository.delete(like);
            }
            weibo.setLikes((int) likeRepository.countByWeiboId(weiboId));
            weiboRepository.save(weibo);
            
            log.info("取消点赞成功: userId={}, weiboId={}", user.getId(), weiboId);
            return Map.of("liked", false, "likes", weibo.getLikes());
        } else {
            // 添加点赞
            Like like = Like.builder()
                    .user(user)
                    .weibo(weibo)
                    .createdAt(LocalDateTime.now())
                    .build();
            likeRepository.save(like);
            
            weibo.setLikes((int) likeRepository.countByWeiboId(weiboId));
            weiboRepository.save(weibo);
            
            log.info("点赞成功: userId={}, weiboId={}", user.getId(), weiboId);
            return Map.of("liked", true, "likes", weibo.getLikes());
        }
    }

    public boolean isLiked(String sessionId, Long weiboId) {
        try {
            User user = userService.getCurrentUser(sessionId);
            return likeRepository.existsByUserIdAndWeiboId(user.getId(), weiboId);
        } catch (BusinessException e) {
            return false;
        }
    }
}