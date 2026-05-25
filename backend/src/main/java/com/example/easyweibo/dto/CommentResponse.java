
package com.example.easyweibo.dto;

import com.example.easyweibo.entity.Comment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentResponse {

    private Long id;
    private Long weiboId;
    private UserResponse user;
    private String content;
    private LocalDateTime createdAt;

    public static CommentResponse fromEntity(Comment comment, UserResponse user) {
        return CommentResponse.builder()
                .id(comment.getId())
                .weiboId(comment.getWeibo().getId())
                .user(user)
                .content(comment.getContent())
                .createdAt(comment.getCreatedAt())
                .build();
    }
}