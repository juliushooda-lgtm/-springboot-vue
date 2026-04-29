package com.market.module.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.market.common.constant.RedisKeyConstant;
import com.market.common.exception.BusinessException;
import com.market.common.exception.ErrorCode;
import com.market.common.result.PageResult;
import com.market.common.utils.RedisUtil;
import com.market.module.product.dto.ProductDetailVO;
import com.market.module.product.dto.ProductQueryDTO;
import com.market.module.product.entity.*;
import com.market.module.product.mapper.*;
import com.market.module.product.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final ProductFavoriteMapper favoriteMapper;
    private final ProductLikeMapper likeMapper;
    private final ProductImageMapper imageMapper;
    private final RedisUtil redisUtil;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RedissonClient redissonClient;

    public ProductServiceImpl(ProductMapper productMapper,
                              ProductFavoriteMapper favoriteMapper,
                              ProductLikeMapper likeMapper,
                              ProductImageMapper imageMapper,
                              RedisUtil redisUtil,
                              RedisTemplate<String, Object> redisTemplate,
                              RedissonClient redissonClient) {
        this.productMapper = productMapper;
        this.favoriteMapper = favoriteMapper;
        this.likeMapper = likeMapper;
        this.imageMapper = imageMapper;
        this.redisUtil = redisUtil;
        this.redisTemplate = redisTemplate;
        this.redissonClient = redissonClient;
    }

    /**
     * 分页查询商品列表
     */
    @Override
    public PageResult<ProductDetailVO> getProductList(ProductQueryDTO query) {
        Page<ProductDetailVO> page = new Page<>(query.getPage(), query.getSize());
        IPage<ProductDetailVO> result = productMapper.selectProductPage(page, query);
        
        return new PageResult<>(
            result.getTotal(),
            (int) result.getCurrent(),
            (int) result.getSize(),
            result.getRecords()
        );
    }

    /**
     * 获取热门商品列表（带缓存）
     * 缓存策略：
     * 1. 设置较短的过期时间（5分钟）
     * 2. 添加随机过期时间，防止缓存雪崩
     */
    @Override
    public PageResult<ProductDetailVO> getHotProductList(Integer page, Integer size) {
        String cacheKey = RedisKeyConstant.PRODUCT_HOT_LIST + ":" + page + ":" + size;
        
        // 先查缓存
        Object cached = redisUtil.get(cacheKey);
        if (cached != null) {
            log.info("热门商品列表命中缓存: {}", cacheKey);
            return (PageResult<ProductDetailVO>) cached;
        }
        
        // 查询数据库（按浏览量排序）
        ProductQueryDTO query = new ProductQueryDTO();
        query.setPage(page);
        query.setSize(size);
        query.setSort("hot_desc");
        
        PageResult<ProductDetailVO> result = getProductList(query);
        
        // 写入缓存，添加随机过期时间（5分钟 + 0-60秒随机值）防止缓存雪崩
        long expireTime = RedisKeyConstant.PRODUCT_HOT_LIST_EXPIRE + new Random().nextInt(60);
        redisUtil.set(cacheKey, result, expireTime, TimeUnit.SECONDS);
        
        log.info("热门商品列表写入缓存: {}, 过期时间: {}秒", cacheKey, expireTime);
        return result;
    }

    /**
     * 获取商品详情（带缓存，防击穿）
     * 缓存策略：
     * 1. 使用Redisson分布式锁防止缓存击穿
     * 2. 双重检查锁定（DCL）
     * 3. 添加随机过期时间防止缓存雪崩
     */
    @Override
    public ProductDetailVO getProductDetail(Long productId) {
        String cacheKey = RedisKeyConstant.getProductDetailKey(productId);
        
        // 第一次查缓存
        Object cached = redisUtil.get(cacheKey);
        if (cached != null) {
            log.info("商品详情命中缓存: productId={}", productId);
            return (ProductDetailVO) cached;
        }
        
        // 使用Redisson分布式锁防止缓存击穿
        String lockKey = "lock:product:detail:" + productId;
        RLock lock = redissonClient.getLock(lockKey);
        
        try {
            // 尝试获取锁，最多等待5秒，锁自动释放时间10秒
            boolean isLocked = lock.tryLock(5, 10, TimeUnit.SECONDS);
            
            if (!isLocked) {
                log.warn("获取商品详情锁失败: productId={}", productId);
                throw new BusinessException(ErrorCode.LOCK_ACQUIRE_FAILED);
            }
            
            // 双重检查：再次查缓存
            cached = redisUtil.get(cacheKey);
            if (cached != null) {
                log.info("商品详情二次命中缓存: productId={}", productId);
                return (ProductDetailVO) cached;
            }
            
            // 查询数据库
            ProductDetailVO detail = productMapper.selectProductDetail(productId);
            if (detail == null) {
                log.warn("商品不存在: productId={}", productId);
                throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
            }
            
            // 写入缓存，添加随机过期时间（30分钟 + 0-300秒随机值）
            long expireTime = RedisKeyConstant.PRODUCT_DETAIL_EXPIRE + new Random().nextInt(300);
            redisUtil.set(cacheKey, detail, expireTime, TimeUnit.SECONDS);
            
            log.info("商品详情写入缓存: productId={}, 过期时间: {}秒", productId, expireTime);
            return detail;
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取商品详情锁被中断: productId={}", productId, e);
            throw new BusinessException(ErrorCode.LOCK_ACQUIRE_FAILED);
        } finally {
            // 释放锁
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 增加浏览量
     * 异步更新，不影响主流程
     */
    @Override
    public void incrementViewCount(Long productId) {
        try {
            productMapper.incrementViewCount(productId);
            String cacheKey = RedisKeyConstant.getProductDetailKey(productId);
            Object cached = redisUtil.get(cacheKey);
            if (cached != null) {
                ProductDetailVO detail = (ProductDetailVO) cached;
                detail.setViewCount(detail.getViewCount() + 1);
                Long expire = redisUtil.getExpire(cacheKey);
                if (expire != null && expire > 0) redisUtil.set(cacheKey, detail, expire, TimeUnit.SECONDS);
            }
        } catch (Exception e) {
            log.error("增加浏览量失败: productId={}", productId, e);
        }
    }

    @Override
    @Transactional
    public Long publishProduct(Long userId, Map<String, Object> body) {
        Product product = new Product();
        product.setUserId(userId);
        product.setTitle((String) body.get("title"));
        product.setDescription((String) body.get("description"));
        product.setPrice(new BigDecimal(body.get("price").toString()));
        if (body.get("originalPrice") != null)
            product.setOriginalPrice(new BigDecimal(body.get("originalPrice").toString()));
        product.setCategoryId(Long.valueOf(body.get("categoryId").toString()));
        product.setConditionType((Integer) body.get("conditionType"));
        product.setLocation((String) body.getOrDefault("location", ""));
        product.setStock(1);
        product.setStatus(1);
        product.setViewCount(0); product.setLikeCount(0);
        product.setFavoriteCount(0); product.setCommentCount(0);
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        productMapper.insert(product);

        // 保存图片
        List<String> images = (List<String>) body.get("images");
        if (images != null) {
            for (int i = 0; i < images.size(); i++) {
                ProductImage img = new ProductImage();
                img.setProductId(product.getId());
                img.setImageUrl(images.get(i));
                img.setSortOrder(i + 1);
                img.setIsMain(i == 0 ? 1 : 0);
                img.setCreatedAt(LocalDateTime.now());
                imageMapper.insert(img);
            }
        }
        return product.getId();
    }

    @Override
    @Transactional
    public void updateProduct(Long userId, Long productId, Map<String, Object> body) {
        Product product = productMapper.selectById(productId);
        if (product == null) throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        if (!product.getUserId().equals(userId)) throw new BusinessException(ErrorCode.FORBIDDEN);

        if (body.containsKey("title")) product.setTitle((String) body.get("title"));
        if (body.containsKey("description")) product.setDescription((String) body.get("description"));
        if (body.containsKey("price")) product.setPrice(new BigDecimal(body.get("price").toString()));
        if (body.containsKey("originalPrice") && body.get("originalPrice") != null)
            product.setOriginalPrice(new BigDecimal(body.get("originalPrice").toString()));
        if (body.containsKey("conditionType")) product.setConditionType((Integer) body.get("conditionType"));
        if (body.containsKey("location")) product.setLocation((String) body.get("location"));
        if (body.containsKey("status")) product.setStatus((Integer) body.get("status"));
        product.setUpdatedAt(LocalDateTime.now());
        productMapper.updateById(product);
        redisUtil.delete(RedisKeyConstant.getProductDetailKey(productId));
    }

    @Override
    @Transactional
    public void deleteProduct(Long userId, Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null) throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        if (!product.getUserId().equals(userId)) throw new BusinessException(ErrorCode.FORBIDDEN);
        productMapper.deleteById(productId);
        redisUtil.delete(RedisKeyConstant.getProductDetailKey(productId));
    }

    @Override
    @Transactional
    public void likeProduct(Long userId, Long productId) {
        Long count = likeMapper.selectCount(new LambdaQueryWrapper<ProductLike>()
                .eq(ProductLike::getUserId, userId).eq(ProductLike::getProductId, productId));
        if (count > 0) return;
        ProductLike like = new ProductLike();
        like.setUserId(userId); like.setProductId(productId);
        like.setCreatedAt(LocalDateTime.now());
        likeMapper.insert(like);
        productMapper.incrementLikeCount(productId);
    }

    @Override
    @Transactional
    public void unlikeProduct(Long userId, Long productId) {
        likeMapper.delete(new LambdaQueryWrapper<ProductLike>()
                .eq(ProductLike::getUserId, userId).eq(ProductLike::getProductId, productId));
        productMapper.decrementLikeCount(productId);
    }

    @Override
    @Transactional
    public void favoriteProduct(Long userId, Long productId) {
        Long count = favoriteMapper.selectCount(new LambdaQueryWrapper<ProductFavorite>()
                .eq(ProductFavorite::getUserId, userId).eq(ProductFavorite::getProductId, productId));
        if (count > 0) return;
        ProductFavorite fav = new ProductFavorite();
        fav.setUserId(userId); fav.setProductId(productId);
        fav.setCreatedAt(LocalDateTime.now());
        favoriteMapper.insert(fav);
        productMapper.incrementFavoriteCount(productId);
    }

    @Override
    @Transactional
    public void unfavoriteProduct(Long userId, Long productId) {
        favoriteMapper.delete(new LambdaQueryWrapper<ProductFavorite>()
                .eq(ProductFavorite::getUserId, userId).eq(ProductFavorite::getProductId, productId));
        productMapper.decrementFavoriteCount(productId);
    }

    @Override
    public PageResult<ProductDetailVO> getMyProducts(Long userId, Integer page, Integer size) {
        Page<ProductDetailVO> p = new Page<>(page, size);
        IPage<ProductDetailVO> result = productMapper.selectMyProducts(p, userId);
        return new PageResult<>(result.getTotal(), (int) result.getCurrent(), (int) result.getSize(), result.getRecords());
    }

    @Override
    public PageResult<ProductDetailVO> getMyFavorites(Long userId, Integer page, Integer size) {
        Page<ProductDetailVO> p = new Page<>(page, size);
        IPage<ProductDetailVO> result = productMapper.selectMyFavorites(p, userId);
        return new PageResult<>(result.getTotal(), (int) result.getCurrent(), (int) result.getSize(), result.getRecords());
    }
}
