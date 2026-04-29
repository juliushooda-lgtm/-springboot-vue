package com.market.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 错误码枚举
 */
@Getter
@AllArgsConstructor
public enum ErrorCode {
    
    // 通用错误码
    SUCCESS(200, "success"),
    PARAMS_ERROR(400, "请求参数错误"),
    UNAUTHORIZED(401, "未认证或Token过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    CONFLICT(409, "资源冲突"),
    INTERNAL_ERROR(500, "服务器内部错误"),
    
    // 用户相关 1xxx
    USER_NOT_FOUND(1001, "用户不存在"),
    USERNAME_PASSWORD_ERROR(1002, "用户名或密码错误"),
    USERNAME_EXISTS(1003, "用户名已存在"),
    EMAIL_EXISTS(1004, "邮箱已存在"),
    PHONE_EXISTS(1005, "手机号已存在"),
    CAPTCHA_ERROR(1006, "验证码错误"),
    USER_DISABLED(1007, "用户已被禁用"),
    
    // 商品相关 2xxx
    PRODUCT_NOT_FOUND(2001, "商品不存在"),
    PRODUCT_OFF_SHELF(2002, "商品已下架"),
    STOCK_NOT_ENOUGH(2003, "库存不足"),
    PRODUCT_SOLD_OUT(2004, "商品已售出"),
    
    // 订单相关 3xxx
    ORDER_NOT_FOUND(3001, "订单不存在"),
    ORDER_STATUS_ERROR(3002, "订单状态不允许此操作"),
    ORDER_CREATE_FAILED(3003, "订单创建失败"),
    
    // 缓存相关 4xxx
    CACHE_ERROR(4001, "缓存操作失败"),
    LOCK_ACQUIRE_FAILED(4002, "获取锁失败");
    
    private final Integer code;
    private final String message;
}
