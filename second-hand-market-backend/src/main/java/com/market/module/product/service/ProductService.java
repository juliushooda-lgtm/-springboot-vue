package com.market.module.product.service;

import com.market.common.result.PageResult;
import com.market.module.product.dto.ProductDetailVO;
import com.market.module.product.dto.ProductQueryDTO;

public interface ProductService {
    PageResult<ProductDetailVO> getProductList(ProductQueryDTO query);
    PageResult<ProductDetailVO> getHotProductList(Integer page, Integer size);
    ProductDetailVO getProductDetail(Long productId);
    void incrementViewCount(Long productId);
    Long publishProduct(Long userId, java.util.Map<String, Object> body);
    void updateProduct(Long userId, Long productId, java.util.Map<String, Object> body);
    void deleteProduct(Long userId, Long productId);
    void likeProduct(Long userId, Long productId);
    void unlikeProduct(Long userId, Long productId);
    void favoriteProduct(Long userId, Long productId);
    void unfavoriteProduct(Long userId, Long productId);
    PageResult<ProductDetailVO> getMyProducts(Long userId, Integer page, Integer size);
    PageResult<ProductDetailVO> getMyFavorites(Long userId, Integer page, Integer size);
}
