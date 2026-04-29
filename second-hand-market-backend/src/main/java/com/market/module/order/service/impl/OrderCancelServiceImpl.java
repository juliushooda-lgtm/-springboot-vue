package com.market.module.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.market.common.constant.RedisKeyConstant;
import com.market.common.utils.RedisUtil;
import com.market.module.order.entity.Order;
import com.market.module.order.mapper.OrderMapper;
import com.market.module.order.service.OrderCancelService;
import com.market.module.product.mapper.ProductMapper;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBlockingQueue;
import org.redisson.api.RDelayedQueue;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 订单取消服务实现类
 * 
 * 实现方案：使用 Redisson 延迟队列
 * 
 * 流程：
 * 1. 订单创建后，将订单号放入延迟队列（30分钟延迟）
 * 2. 后台线程监听延迟队列，取出超时订单
 * 3. 检查订单状态，如果仍是待支付，则自动取消并回滚库存
 * 4. 如果用户已支付，从延迟队列中移除
 */
@Slf4j
@Service
public class OrderCancelServiceImpl implements OrderCancelService {

    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final RedisUtil redisUtil;
    private final RedissonClient redissonClient;

    // 延迟队列名称
    private static final String DELAY_QUEUE_NAME = "order:cancel:delay:queue";
    // 订单超时时间（30分钟）
    private static final long ORDER_TIMEOUT_MINUTES = 30;

    public OrderCancelServiceImpl(OrderMapper orderMapper,
                                 ProductMapper productMapper,
                                 RedisUtil redisUtil,
                                 RedissonClient redissonClient) {
        this.orderMapper = orderMapper;
        this.productMapper = productMapper;
        this.redisUtil = redisUtil;
        this.redissonClient = redissonClient;
    }

    /**
     * 添加订单到延迟队列
     */
    @Override
    public void addOrderToDelayQueue(String orderNo) {
        try {
            // 获取阻塞队列
            RBlockingQueue<String> blockingQueue = redissonClient.getBlockingQueue(DELAY_QUEUE_NAME);
            
            // 获取延迟队列
            RDelayedQueue<String> delayedQueue = redissonClient.getDelayedQueue(blockingQueue);
            
            // 添加到延迟队列，30分钟后执行
            delayedQueue.offer(orderNo, ORDER_TIMEOUT_MINUTES, TimeUnit.MINUTES);
            
            log.info("订单已加入延迟队列: orderNo={}, 将在{}分钟后自动取消", 
                    orderNo, ORDER_TIMEOUT_MINUTES);
        } catch (Exception e) {
            log.error("添加订单到延迟队列失败: orderNo={}", orderNo, e);
        }
    }

    /**
     * 取消超时未支付的订单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelUnpaidOrder(String orderNo) {
        log.info("开始处理超时订单: orderNo={}", orderNo);

        // 查询订单
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderNo, orderNo);
        Order order = orderMapper.selectOne(wrapper);

        if (order == null) {
            log.warn("订单不存在: orderNo={}", orderNo);
            return;
        }

        // 检查订单状态
        if (order.getStatus() != 1) {
            // 订单状态不是待支付，说明已经支付或已取消
            log.info("订单状态不是待支付，无需取消: orderNo={}, status={}", orderNo, order.getStatus());
            return;
        }

        try {
            // 更新订单状态为已取消
            order.setStatus(5);  // 5-已取消
            order.setCancelTime(LocalDateTime.now());
            order.setCancelReason("超时未支付，系统自动取消");
            orderMapper.updateById(order);

            // 回滚数据库库存
            int updateCount = productMapper.rollbackStock(order.getProductId(), order.getQuantity());
            if (updateCount > 0) {
                log.info("数据库库存回滚成功: productId={}, quantity={}", 
                        order.getProductId(), order.getQuantity());
            }

            // 回滚Redis库存
            String stockKey = RedisKeyConstant.getProductStockKey(order.getProductId());
            if (redisUtil.hasKey(stockKey)) {
                redisUtil.rollbackStock(stockKey, order.getQuantity());
                log.info("Redis库存回滚成功: productId={}, quantity={}", 
                        order.getProductId(), order.getQuantity());
            }

            log.info("订单自动取消成功: orderNo={}", orderNo);

            // TODO: 发送消息通知用户订单已取消

        } catch (Exception e) {
            log.error("取消订单失败: orderNo={}", orderNo, e);
            throw e;
        }
    }

    /**
     * 移除延迟队列中的订单（用户已支付）
     */
    @Override
    public void removeOrderFromDelayQueue(String orderNo) {
        try {
            // 获取阻塞队列
            RBlockingQueue<String> blockingQueue = redissonClient.getBlockingQueue(DELAY_QUEUE_NAME);
            
            // 获取延迟队列
            RDelayedQueue<String> delayedQueue = redissonClient.getDelayedQueue(blockingQueue);
            
            // 从延迟队列中移除
            boolean removed = delayedQueue.remove(orderNo);
            
            if (removed) {
                log.info("订单已从延迟队列移除: orderNo={}", orderNo);
            } else {
                log.warn("订单不在延迟队列中: orderNo={}", orderNo);
            }
        } catch (Exception e) {
            log.error("移除订单失败: orderNo={}", orderNo, e);
        }
    }
}
