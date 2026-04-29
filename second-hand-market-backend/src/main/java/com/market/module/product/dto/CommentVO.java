package com.market.module.product.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论VO（树形结构）
 */
@Data
public class CommentVO implements Serializable {
    
    private Long id;
    
    private Long productId;
    
    private Long parentId;
    
    private String content;
    
    private Integer likeCount;
    
    private LocalDateTime createdAt;
    
    // 评论用户信息
    private UserInfo user;
    
    // 子评论列表
    private List<CommentVO> children;
    
    @Data
    public static class UserInfo implements Serializable {
        private Long id;
        private String nickname;
        private String avatar;
    }
}
