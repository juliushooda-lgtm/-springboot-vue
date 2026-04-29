package com.market.module.order.service;

/**
 * 订单取消服务接口
 */
public interface OrderCancelService {
    
    /**
     * 添加订单到延迟队列（30分钟后自动取消）
     */
    void addOrderToDelayQueue(String orderNo);
    
    /**
     * 取消超时未支付的订单
     */
    void cancelUnpaidOrder(String orderNo);
    
    /**
     * 移除延迟队列中的订单（用户已支付）
     */
    void removeOrderFromDelayQueue(String orderNo);
}
