package com.market.module.product.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品查询DTO
 */
@Data
public class ProductQueryDTO {
    
    private Integer page = 1;
    
    private Integer size = 20;
    
    private Long categoryId;
    
    private String keyword;
    
    private BigDecimal minPrice;
    
    private BigDecimal maxPrice;
    
    private Integer conditionType;
    
    private String location;
    
    /**
     * 排序方式：time_desc, time_asc, price_desc, price_asc, hot_desc, like_desc
     */
    private String sort = "time_desc";
}
