
package com.example.easyweibo.dto;

import com.example.easyweibo.entity.Weibo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeiboResponse {

    private Long id;
    private UserResponse user;
    private String content;
    private List<String> images;
    private Integer likes;
    private Integer comments;
    private Boolean liked;
    private LocalDateTime createdAt;

    public static WeiboResponse fromEntity(Weibo weibo, UserResponse user, Boolean liked) {
        List<String> images = null;
        if (weibo.getImageUrls() != null && !weibo.getImageUrls().isEmpty()) {
            images = List.of(weibo.getImageUrls().split(","));
        }
        
        return WeiboResponse.builder()
                .id(weibo.getId())
                .user(user)
                .content(weibo.getContent())
                .images(images)
                .likes(weibo.getLikes())
                .comments(weibo.getComments())
                .liked(liked)
                .createdAt(weibo.getCreatedAt())
                .build();
    }
}