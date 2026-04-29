package com.market.module.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.market.common.exception.BusinessException;
import com.market.common.exception.ErrorCode;
import com.market.common.result.PageResult;
import com.market.module.product.dto.CommentDTO;
import com.market.module.product.dto.CommentVO;
import com.market.module.product.entity.Product;
import com.market.module.product.entity.ProductComment;
import com.market.module.product.mapper.ProductCommentMapper;
import com.market.module.product.mapper.ProductMapper;
import com.market.module.product.service.CommentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 评论服务实现类
 */
@Slf4j
@Service
public class CommentServiceImpl implements CommentService {

    private final ProductCommentMapper commentMapper;
    private final ProductMapper productMapper;

    public CommentServiceImpl(ProductCommentMapper commentMapper, ProductMapper productMapper) {
        this.commentMapper = commentMapper;
        this.productMapper = productMapper;
    }

    /**
     * 发表评论
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addComment(Long userId, CommentDTO dto) {
        // 校验商品是否存在
        Product product = productMapper.selectById(dto.getProductId());
        if (product == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }

        // 如果是回复评论，校验父评论是否存在
        if (dto.getParentId() != null && dto.getParentId() > 0) {
            ProductComment parentComment = commentMapper.selectById(dto.getParentId());
            if (parentComment == null) {
                throw new BusinessException("父评论不存在");
            }
            if (!parentComment.getProductId().equals(dto.getProductId())) {
                throw new BusinessException("父评论不属于该商品");
            }
        }

        // 创建评论
        ProductComment comment = new ProductComment();
        comment.setProductId(dto.getProductId());
        comment.setUserId(userId);
        comment.setParentId(dto.getParentId() == null ? 0L : dto.getParentId());
        comment.setContent(dto.getContent());

        commentMapper.insert(comment);

        // 更新商品评论数
        productMapper.incrementCommentCount(dto.getProductId());

        log.info("用户 {} 发表评论成功: commentId={}", userId, comment.getId());
    }

    /**
     * 删除评论
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long userId, Long commentId) {
        ProductComment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }

        // 只能删除自己的评论
        if (!comment.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        // 删除评论
        commentMapper.deleteById(commentId);

        // 删除子评论
        LambdaQueryWrapper<ProductComment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductComment::getParentId, commentId);
        commentMapper.delete(wrapper);

        // 更新商品评论数
        productMapper.decrementCommentCount(comment.getProductId());

        log.info("用户 {} 删除评论成功: commentId={}", userId, commentId);
    }

    /**
     * 获取商品评论列表（树形结构）
     */
    @Override
    public List<CommentVO> getCommentTree(Long productId) {
        // 查询所有评论
        List<CommentVO> allComments = commentMapper.selectCommentListByProductId(productId);

        if (allComments.isEmpty()) {
            return new ArrayList<>();
        }

        // 构建树形结构
        return buildCommentTree(allComments);
    }

    /**
     * 获取商品评论列表（分页）
     */
    @Override
    public PageResult<CommentVO> getCommentList(Long productId, Integer page, Integer size) {
        Page<CommentVO> pageParam = new Page<>(page, size);
        IPage<CommentVO> result = commentMapper.selectCommentPage(pageParam, productId);

        // 为每个顶级评论加载子评论（最多3条）
        for (CommentVO comment : result.getRecords()) {
            if (comment.getParentId() == 0) {
                List<CommentVO> children = commentMapper.selectChildComments(comment.getId(), 3);
                comment.setChildren(children);
            }
        }

        return new PageResult<>(
            result.getTotal(),
            (int) result.getCurrent(),
            (int) result.getSize(),
            result.getRecords()
        );
    }

    /**
     * 构建评论树
     */
    private List<CommentVO> buildCommentTree(List<CommentVO> allComments) {
        // 按父ID分组
        Map<Long, List<CommentVO>> commentMap = allComments.stream()
                .collect(Collectors.groupingBy(CommentVO::getParentId));

        // 获取顶级评论
        List<CommentVO> rootComments = commentMap.getOrDefault(0L, new ArrayList<>());

        // 递归构建树
        for (CommentVO root : rootComments) {
            buildChildren(root, commentMap);
        }

        return rootComments;
    }

    /**
     * 递归构建子评论
     */
    private void buildChildren(CommentVO parent, Map<Long, List<CommentVO>> commentMap) {
        List<CommentVO> children = commentMap.get(parent.getId());
        if (children != null && !children.isEmpty()) {
            parent.setChildren(children);
            for (CommentVO child : children) {
                buildChildren(child, commentMap);
            }
        }
    }
}
