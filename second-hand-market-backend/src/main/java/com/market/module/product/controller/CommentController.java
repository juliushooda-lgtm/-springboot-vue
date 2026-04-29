package com.market.module.product.controller;

import com.market.common.result.PageResult;
import com.market.common.result.Result;
import com.market.module.product.dto.CommentDTO;
import com.market.module.product.dto.CommentVO;
import com.market.module.product.service.CommentService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评论控制器
 */
@Slf4j
@RestController
@RequestMapping("/products/{productId}/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    /**
     * 获取商品评论列表（树形结构）
     */
    @GetMapping("/tree")
    public Result<List<CommentVO>> getCommentTree(@PathVariable Long productId) {
        log.info("获取商品评论树: productId={}", productId);
        List<CommentVO> comments = commentService.getCommentTree(productId);
        return Result.success(comments);
    }

    /**
     * 获取商品评论列表（分页）
     */
    @GetMapping
    public Result<PageResult<CommentVO>> getCommentList(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        log.info("获取商品评论列表: productId={}, page={}, size={}", productId, page, size);
        PageResult<CommentVO> result = commentService.getCommentList(productId, page, size);
        return Result.success(result);
    }

    /**
     * 发表评论
     * TODO: 从JWT Token中获取userId
     */
    @PostMapping
    public Result<String> addComment(
            @PathVariable Long productId,
            @Valid @RequestBody CommentDTO dto) {
        // 模拟从Token中获取userId
        Long userId = 1L;
        
        dto.setProductId(productId);
        log.info("发表评论: userId={}, dto={}", userId, dto);
        commentService.addComment(userId, dto);
        return Result.success("评论成功", "评论成功");
    }

    /**
     * 删除评论
     * TODO: 从JWT Token中获取userId
     */
    @DeleteMapping("/{commentId}")
    public Result<String> deleteComment(
            @PathVariable Long productId,
            @PathVariable Long commentId) {
        // 模拟从Token中获取userId
        Long userId = 1L;
        
        log.info("删除评论: userId={}, commentId={}", userId, commentId);
        commentService.deleteComment(userId, commentId);
        return Result.success("删除成功", "删除成功");
    }
}
