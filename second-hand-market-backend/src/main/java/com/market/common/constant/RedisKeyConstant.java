package com.market.common.constant;

/**
 * Redis Key 常量
 */
public class RedisKeyConstant {
    
    // Token相关
    public static final String TOKEN_PREFIX = "token:";
    public static final String REFRESH_TOKEN_PREFIX = "refresh_token:";
    
    // 用户相关
    public static final String USER_INFO_PREFIX = "user:info:";
    
    // 商品相关
    public static final String PRODUCT_DETAIL_PREFIX = "product:detail:";
    public static final String PRODUCT_HOT_LIST = "product:hot:list";
    public static final String PRODUCT_STOCK_PREFIX = "product:stock:";
    
    // 分布式锁
    public static final String LOCK_PRODUCT_STOCK_PREFIX = "lock:product:stock:";
    public static final String LOCK_ORDER_CREATE_PREFIX = "lock:order:create:";
    
    // 订单相关
    public static final String ORDER_PREFIX = "order:";
    
    // 缓存过期时间（秒）
    public static final long TOKEN_EXPIRE = 7200L;  // 2小时
    public static final long REFRESH_TOKEN_EXPIRE = 604800L;  // 7天
    public static final long USER_INFO_EXPIRE = 3600L;  // 1小时
    public static final long PRODUCT_DETAIL_EXPIRE = 1800L;  // 30分钟
    public static final long PRODUCT_HOT_LIST_EXPIRE = 300L;  // 5分钟
    
    /**
     * 生成Token Key
     */
    public static String getTokenKey(Long userId) {
        return TOKEN_PREFIX + userId;
    }
    
    /**
     * 生成刷新Token Key
     */
    public static String getRefreshTokenKey(Long userId) {
        return REFRESH_TOKEN_PREFIX + userId;
    }
    
    /**
     * 生成用户信息Key
     */
    public static String getUserInfoKey(Long userId) {
        return USER_INFO_PREFIX + userId;
    }
    
    /**
     * 生成商品详情Key
     */
    public static String getProductDetailKey(Long productId) {
        return PRODUCT_DETAIL_PREFIX + productId;
    }
    
    /**
     * 生成商品库存Key
     */
    public static String getProductStockKey(Long productId) {
        return PRODUCT_STOCK_PREFIX + productId;
    }
    
    /**
     * 生成商品库存锁Key
     */
    public static String getProductStockLockKey(Long productId) {
        return LOCK_PRODUCT_STOCK_PREFIX + productId;
    }
    
    /**
     * 生成订单创建锁Key
     */
    public static String getOrderCreateLockKey(Long userId, Long productId) {
        return LOCK_ORDER_CREATE_PREFIX + userId + ":" + productId;
    }
}
