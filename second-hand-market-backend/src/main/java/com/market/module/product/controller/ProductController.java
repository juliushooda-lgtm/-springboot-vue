package com.market.module.product.controller;

import com.market.common.result.PageResult;
import com.market.common.result.Result;
import com.market.common.utils.JwtUtil;
import com.market.module.product.dto.ProductDetailVO;
import com.market.module.product.dto.ProductQueryDTO;
import com.market.module.product.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final JwtUtil jwtUtil;

    private Long getUserId(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (!StringUtils.hasText(auth) || !auth.startsWith("Bearer ")) return 1L;
        Long uid = jwtUtil.getUserIdFromToken(auth.substring(7));
        return uid != null ? uid : 1L;
    }

    @GetMapping
    public Result<PageResult<ProductDetailVO>> getProductList(ProductQueryDTO query) {
        return Result.success(productService.getProductList(query));
    }

    @GetMapping("/hot")
    public Result<PageResult<ProductDetailVO>> getHotProductList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return Result.success(productService.getHotProductList(page, size));
    }

    @GetMapping("/{id}")
    public Result<ProductDetailVO> getProductDetail(@PathVariable Long id) {
        productService.incrementViewCount(id);
        return Result.success(productService.getProductDetail(id));
    }

    @PostMapping
    public Result<Long> publishProduct(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = getUserId(request);
        Long productId = productService.publishProduct(userId, body);
        return Result.success("发布成功", productId);
    }

    @PutMapping("/{id}")
    public Result<String> updateProduct(@PathVariable Long id, @RequestBody Map<String, Object> body,
                                         HttpServletRequest request) {
        productService.updateProduct(getUserId(request), id, body);
        return Result.success("更新成功", "更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteProduct(@PathVariable Long id, HttpServletRequest request) {
        productService.deleteProduct(getUserId(request), id);
        return Result.success("删除成功", "删除成功");
    }

    @PostMapping("/{id}/like")
    public Result<String> likeProduct(@PathVariable Long id, HttpServletRequest request) {
        productService.likeProduct(getUserId(request), id);
        return Result.success("点赞成功", "点赞成功");
    }

    @DeleteMapping("/{id}/like")
    public Result<String> unlikeProduct(@PathVariable Long id, HttpServletRequest request) {
        productService.unlikeProduct(getUserId(request), id);
        return Result.success("取消点赞", "取消点赞");
    }

    @PostMapping("/{id}/favorite")
    public Result<String> favoriteProduct(@PathVariable Long id, HttpServletRequest request) {
        productService.favoriteProduct(getUserId(request), id);
        return Result.success("收藏成功", "收藏成功");
    }

    @DeleteMapping("/{id}/favorite")
    public Result<String> unfavoriteProduct(@PathVariable Long id, HttpServletRequest request) {
        productService.unfavoriteProduct(getUserId(request), id);
        return Result.success("取消收藏", "取消收藏");
    }

    @GetMapping("/my")
    public Result<PageResult<ProductDetailVO>> getMyProducts(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            HttpServletRequest request) {
        return Result.success(productService.getMyProducts(getUserId(request), page, size));
    }

    @GetMapping("/favorites")
    public Result<PageResult<ProductDetailVO>> getMyFavorites(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            HttpServletRequest request) {
        return Result.success(productService.getMyFavorites(getUserId(request), page, size));
    }
}
