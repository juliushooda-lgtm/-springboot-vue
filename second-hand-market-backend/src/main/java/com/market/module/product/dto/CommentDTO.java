package com.market.module.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 评论DTO
 */
@Data
public class CommentDTO {
    
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    
    private Long parentId;  // 父评论ID，0表示顶级评论
    
    @NotBlank(message = "评论内容不能为空")
    private String content;
}
