package com.market.module.product.service;

import com.market.common.result.PageResult;
import com.market.module.product.dto.CommentDTO;
import com.market.module.product.dto.CommentVO;

import java.util.List;

/**
 * 评论服务接口
 */
public interface CommentService {
    
    /**
     * 发表评论
     */
    void addComment(Long userId, CommentDTO dto);
    
    /**
     * 删除评论
     */
    void deleteComment(Long userId, Long commentId);
    
    /**
     * 获取商品评论列表（树形结构）
     */
    List<CommentVO> getCommentTree(Long productId);
    
    /**
     * 获取商品评论列表（分页）
     */
    PageResult<CommentVO> getCommentList(Long productId, Integer page, Integer size);
}
