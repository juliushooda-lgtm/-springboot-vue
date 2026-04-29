package com.market.module.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.market.module.product.dto.CommentVO;
import com.market.module.product.entity.ProductComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品评论Mapper
 */
@Mapper
public interface ProductCommentMapper extends BaseMapper<ProductComment> {
    
    /**
     * 查询商品的所有评论
     */
    List<CommentVO> selectCommentListByProductId(@Param("productId") Long productId);
    
    /**
     * 分页查询商品评论（只查顶级评论）
     */
    IPage<CommentVO> selectCommentPage(Page<CommentVO> page, @Param("productId") Long productId);
    
    /**
     * 查询子评论
     */
    List<CommentVO> selectChildComments(@Param("parentId") Long parentId, @Param("limit") Integer limit);
}
