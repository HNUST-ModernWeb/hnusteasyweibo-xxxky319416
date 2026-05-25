
package com.example.easyweibo.service;

import com.example.easyweibo.dto.WeiboCreateRequest;
import com.example.easyweibo.dto.WeiboResponse;
import com.example.easyweibo.dto.UserResponse;
import com.example.easyweibo.entity.User;
import com.example.easyweibo.entity.Weibo;
import com.example.easyweibo.exception.BusinessException;
import com.example.easyweibo.repository.LikeRepository;
import com.example.easyweibo.repository.WeiboRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeiboService {

    private final WeiboRepository weiboRepository;
    private final LikeRepository likeRepository;
    private final UserService userService;

    @Transactional
    public WeiboResponse createWeibo(String sessionId, WeiboCreateRequest request) {
        User user = userService.getCurrentUser(sessionId);
        
        Weibo weibo = Weibo.builder()
                .user(user)
                .content(request.getContent())
                .imageUrls(request.getImageUrls())
                .likes(0)
                .comments(0)
                .deleted(false)
                .createdAt(LocalDateTime.now())
                .build();
        
        Weibo savedWeibo = weiboRepository.save(weibo);
        log.info("微博发布成功: userId={}, weiboId={}", user.getId(), savedWeibo.getId());
        
        return WeiboResponse.fromEntity(savedWeibo, UserResponse.fromEntity(user), false);
    }

    public Page<WeiboResponse> getWeiboList(String sessionId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Weibo> weiboPage = weiboRepository.findByDeletedFalseOrderByCreatedAtDesc(pageable);
        
        User currentUser = null;
        try {
            currentUser = userService.getCurrentUser(sessionId);
        } catch (BusinessException ignored) {
            // 用户未登录
        }
        
        return weiboPage.map(weibo -> {
            Boolean liked = false;
            if (currentUser != null) {
                liked = likeRepository.existsByUserIdAndWeiboId(currentUser.getId(), weibo.getId());
            }
            return WeiboResponse.fromEntity(weibo, UserResponse.fromEntity(weibo.getUser()), liked);
        });
    }

    public WeiboResponse getWeiboById(String sessionId, Long id) {
        Weibo weibo = weiboRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "微博不存在"));
        
        if (weibo.getDeleted()) {
            throw new BusinessException(404, "微博不存在");
        }
        
        User currentUser = null;
        Boolean liked = false;
        try {
            currentUser = userService.getCurrentUser(sessionId);
            liked = likeRepository.existsByUserIdAndWeiboId(currentUser.getId(), id);
        } catch (BusinessException ignored) {
            // 用户未登录
        }
        
        return WeiboResponse.fromEntity(weibo, UserResponse.fromEntity(weibo.getUser()), liked);
    }

    public List<WeiboResponse> getWeiboByUserId(String sessionId, Long userId) {
        List<Weibo> weibos = weiboRepository.findByUserIdAndDeletedFalseOrderByCreatedAtDesc(userId);
        
        User currentUser = null;
        try {
            currentUser = userService.getCurrentUser(sessionId);
        } catch (BusinessException ignored) {
            // 用户未登录
        }
        
        return weibos.stream().map(weibo -> {
            Boolean liked = false;
            if (currentUser != null) {
                liked = likeRepository.existsByUserIdAndWeiboId(currentUser.getId(), weibo.getId());
            }
            return WeiboResponse.fromEntity(weibo, UserResponse.fromEntity(weibo.getUser()), liked);
        }).collect(Collectors.toList());
    }

    @Transactional
    public WeiboResponse updateWeibo(String sessionId, Long id, WeiboCreateRequest request) {
        User user = userService.getCurrentUser(sessionId);
        Weibo weibo = weiboRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "微博不存在"));
        
        // 检查权限
        if (!weibo.getUser().getId().equals(user.getId()) && user.getRole() != 1) {
            throw new BusinessException(403, "无权限修改此微博");
        }
        
        weibo.setContent(request.getContent());
        if (request.getImageUrls() != null) {
            weibo.setImageUrls(request.getImageUrls());
        }
        weibo.setUpdatedAt(LocalDateTime.now());
        
        Weibo updatedWeibo = weiboRepository.save(weibo);
        log.info("微博更新成功: weiboId={}", id);
        
        Boolean liked = likeRepository.existsByUserIdAndWeiboId(user.getId(), id);
        return WeiboResponse.fromEntity(updatedWeibo, UserResponse.fromEntity(user), liked);
    }

    @Transactional
    public void deleteWeibo(String sessionId, Long id) {
        User user = userService.getCurrentUser(sessionId);
        Weibo weibo = weiboRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "微博不存在"));
        
        // 检查权限
        if (!weibo.getUser().getId().equals(user.getId()) && user.getRole() != 1) {
            throw new BusinessException(403, "无权限删除此微博");
        }
        
        weibo.setDeleted(true);
        weibo.setUpdatedAt(LocalDateTime.now());
        weiboRepository.save(weibo);
        
        log.info("微博删除成功: weiboId={}", id);
    }
}