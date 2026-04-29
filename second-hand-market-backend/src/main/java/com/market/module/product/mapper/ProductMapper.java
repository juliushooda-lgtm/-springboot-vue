package com.market.module.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.market.module.product.dto.ProductDetailVO;
import com.market.module.product.dto.ProductQueryDTO;
import com.market.module.product.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 商品Mapper
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {
    
    /**
     * 分页查询商品列表
     */
    IPage<ProductDetailVO> selectProductPage(Page<ProductDetailVO> page, @Param("query") ProductQueryDTO query);
    
    /**
     * 查询商品详情
     */
    ProductDetailVO selectProductDetail(@Param("productId") Long productId);
    
    /**
     * 增加浏览量
     */
    @Update("UPDATE product SET view_count = view_count + 1 WHERE id = #{productId}")
    int incrementViewCount(@Param("productId") Long productId);
    
    /**
     * 扣减库存（乐观锁）
     */
    @Update("UPDATE product SET stock = stock - #{quantity} WHERE id = #{productId} AND stock >= #{quantity} AND deleted = 0")
    int deductStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);
    
    /**
     * 回滚库存
     */
    @Update("UPDATE product SET stock = stock + #{quantity} WHERE id = #{productId} AND deleted = 0")
    int rollbackStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);
    
    /**
     * 增加评论数
     */
    @Update("UPDATE product SET comment_count = comment_count + 1 WHERE id = #{productId}")
    int incrementCommentCount(@Param("productId") Long productId);
    
    /**
     * 减少评论数
     */
    @Update("UPDATE product SET comment_count = comment_count - 1 WHERE id = #{productId} AND comment_count > 0")
    int decrementCommentCount(@Param("productId") Long productId);

    @Update("UPDATE product SET like_count = like_count + 1 WHERE id = #{productId}")
    int incrementLikeCount(@Param("productId") Long productId);

    @Update("UPDATE product SET like_count = like_count - 1 WHERE id = #{productId} AND like_count > 0")
    int decrementLikeCount(@Param("productId") Long productId);

    @Update("UPDATE product SET favorite_count = favorite_count + 1 WHERE id = #{productId}")
    int incrementFavoriteCount(@Param("productId") Long productId);

    @Update("UPDATE product SET favorite_count = favorite_count - 1 WHERE id = #{productId} AND favorite_count > 0")
    int decrementFavoriteCount(@Param("productId") Long productId);

    IPage<ProductDetailVO> selectMyProducts(Page<ProductDetailVO> page, @Param("userId") Long userId);

    IPage<ProductDetailVO> selectMyFavorites(Page<ProductDetailVO> page, @Param("userId") Long userId);
}
