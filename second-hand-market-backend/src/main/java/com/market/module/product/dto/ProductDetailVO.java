package com.market.module.product.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 商品详情VO
 */
@Data
public class ProductDetailVO implements Serializable {
    
    private Long id;
    
    private String title;
    
    private String description;
    
    private BigDecimal price;
    
    private BigDecimal originalPrice;
    
    private Integer stock;
    
    private Integer conditionType;
    
    private String location;
    
    private Integer status;
    
    private Integer viewCount;
    
    private Integer likeCount;
    
    private Integer favoriteCount;
    
    private Integer commentCount;
    
    // 用于接收 SQL 的 GROUP_CONCAT 结果，不对外暴露
    @JsonIgnore
    private String imageUrls;
    
    private SellerInfo seller;
    
    private LocalDateTime createdAt;
    
    /**
     * 获取图片列表（自动将逗号分隔的字符串转为 List）
     */
    public List<String> getImages() {
        if (imageUrls == null || imageUrls.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.asList(imageUrls.split(","));
    }
    
    /**
     * 设置图片列表（将 List 转为逗号分隔的字符串）
     */
    public void setImages(List<String> images) {
        if (images == null || images.isEmpty()) {
            this.imageUrls = null;
        } else {
            this.imageUrls = String.join(",", images);
        }
    }
    
    @Data
    public static class SellerInfo implements Serializable {
        private Long id;
        private String nickname;
        private String avatar;
        private Integer creditScore;
    }
}
