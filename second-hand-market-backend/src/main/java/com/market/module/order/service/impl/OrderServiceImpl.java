package com.market.module.order.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.market.common.constant.RedisKeyConstant;
import com.market.common.exception.BusinessException;
import com.market.common.exception.ErrorCode;
import com.market.common.utils.RedisUtil;
import com.market.module.order.dto.CreateOrderDTO;
import com.market.module.order.entity.Order;
import com.market.module.order.mapper.OrderMapper;
import com.market.module.order.service.OrderCancelService;
import com.market.module.order.service.OrderService;
import com.market.module.product.entity.Product;
import com.market.module.product.mapper.ProductMapper;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 订单服务实现类
 * 
 * 防超卖核心逻辑：
 * 1. Redis + Lua脚本进行库存预扣减（原子操作）
 * 2. 分布式锁防止并发创建订单
 * 3. 数据库乐观锁作为最后一道防线
 * 4. 失败时回滚Redis库存
 */
@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final RedisUtil redisUtil;
    private final RedissonClient redissonClient;
    private final OrderCancelService orderCancelService;

    public OrderServiceImpl(OrderMapper orderMapper,
                          ProductMapper productMapper,
                          RedisUtil redisUtil,
                          RedissonClient redissonClient,
                          OrderCancelService orderCancelService) {
        this.orderMapper = orderMapper;
        this.productMapper = productMapper;
        this.redisUtil = redisUtil;
        this.redissonClient = redissonClient;
        this.orderCancelService = orderCancelService;
    }

    /**
     * 创建订单（防超卖）
     * 
     * 流程：
     * 1. 获取分布式锁（防止同一用户重复下单）
     * 2. 校验商品信息
     * 3. 初始化Redis库存（如果不存在）
     * 4. 使用Lua脚本扣减Redis库存（原子操作）
     * 5. 扣减数据库库存（乐观锁）
     * 6. 创建订单记录
     * 7. 失败时回滚Redis库存
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order createOrder(Long userId, CreateOrderDTO dto) {
        Long productId = dto.getProductId();
        Integer quantity = dto.getQuantity();
        
        log.info("开始创建订单: userId={}, productId={}, quantity={}", userId, productId, quantity);
        
        // 1. 获取分布式锁（防止同一用户对同一商品重复下单）
        String lockKey = RedisKeyConstant.getOrderCreateLockKey(userId, productId);
        RLock lock = redissonClient.getLock(lockKey);
        
        try {
            // 尝试获取锁，最多等待3秒，锁自动释放时间10秒
            boolean isLocked = lock.tryLock(3, 10, TimeUnit.SECONDS);
            if (!isLocked) {
                log.warn("获取订单创建锁失败: userId={}, productId={}", userId, productId);
                throw new BusinessException(ErrorCode.LOCK_ACQUIRE_FAILED);
            }
            
            // 2. 查询商品信息
            Product product = productMapper.selectById(productId);
            if (product == null) {
                throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
            }
            
            // 校验商品状态
            if (product.getStatus() != 1) {
                throw new BusinessException(ErrorCode.PRODUCT_OFF_SHELF);
            }
            
            // 校验库存
            if (product.getStock() < quantity) {
                throw new BusinessException(ErrorCode.STOCK_NOT_ENOUGH);
            }
            
            // 不能购买自己的商品
            if (product.getUserId().equals(userId)) {
                throw new BusinessException("不能购买自己的商品");
            }
            
            // 3. 初始化Redis库存（如果不存在）
            String stockKey = RedisKeyConstant.getProductStockKey(productId);
            if (!redisUtil.hasKey(stockKey)) {
                // 从数据库同步库存到Redis
                redisUtil.set(stockKey, product.getStock(), 1, TimeUnit.HOURS);
                log.info("初始化Redis库存: productId={}, stock={}", productId, product.getStock());
            }
            
            // 4. 使用Lua脚本扣减Redis库存（原子操作，防止超卖）
            Long deductResult = redisUtil.deductStock(stockKey, quantity);
            
            if (deductResult == -1) {
                throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
            } else if (deductResult == 0) {
                log.warn("Redis库存不足: productId={}, quantity={}", productId, quantity);
                throw new BusinessException(ErrorCode.STOCK_NOT_ENOUGH);
            }
            
            log.info("Redis库存扣减成功: productId={}, quantity={}", productId, quantity);
            
            try {
                // 5. 扣减数据库库存（乐观锁，最后一道防线）
                int updateCount = productMapper.deductStock(productId, quantity);
                if (updateCount == 0) {
                    log.error("数据库库存扣减失败: productId={}, quantity={}", productId, quantity);
                    // 回滚Redis库存
                    redisUtil.rollbackStock(stockKey, quantity);
                    throw new BusinessException(ErrorCode.STOCK_NOT_ENOUGH);
                }
                
                log.info("数据库库存扣减成功: productId={}, quantity={}", productId, quantity);
                
                // 6. 创建订单
                Order order = buildOrder(userId, product, dto);
                orderMapper.insert(order);
                
                // 7. 添加到延迟队列（30分钟后自动取消）
                orderCancelService.addOrderToDelayQueue(order.getOrderNo());
                
                log.info("订单创建成功: orderNo={}, userId={}, productId={}", 
                        order.getOrderNo(), userId, productId);
                
                return order;
                
            } catch (Exception e) {
                // 发生异常，回滚Redis库存
                log.error("创建订单失败，回滚Redis库存: productId={}, quantity={}", productId, quantity, e);
                redisUtil.rollbackStock(stockKey, quantity);
                throw e;
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取订单创建锁被中断: userId={}, productId={}", userId, productId, e);
            throw new BusinessException(ErrorCode.LOCK_ACQUIRE_FAILED);
        } finally {
            // 释放锁
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 构建订单对象
     */
    private Order buildOrder(Long userId, Product product, CreateOrderDTO dto) {
        Order order = new Order();
        
        // 生成订单号（使用Hutool的雪花算法）
        order.setOrderNo(IdUtil.getSnowflakeNextIdStr());
        
        // 买卖双方
        order.setBuyerId(userId);
        order.setSellerId(product.getUserId());
        
        // 商品信息快照
        order.setProductId(product.getId());
        order.setProductTitle(product.getTitle());
        // TODO: 获取商品主图
        order.setProductImage(null);
        
        // 价格信息
        order.setQuantity(dto.getQuantity());
        order.setPrice(product.getPrice());
        order.setTotalAmount(product.getPrice().multiply(new BigDecimal(dto.getQuantity())));
        
        // 订单状态：1-待支付
        order.setStatus(1);
        
        // 备注
        order.setRemark(dto.getRemark());
        
        // TODO: 设置收货地址信息（从addressId查询）
        
        return order;
    }
    
    /**
     * 支付订单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long userId, String orderNo) {
        log.info("开始支付订单: userId={}, orderNo={}", userId, orderNo);
        
        // 查询订单
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderNo, orderNo);
        Order order = orderMapper.selectOne(wrapper);
        
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        
        // 校验订单所属
        if (!order.getBuyerId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        
        // 校验订单状态
        if (order.getStatus() != 1) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR);
        }
        
        // 更新订单状态为待发货
        order.setStatus(2);  // 2-待发货
        order.setPaymentTime(LocalDateTime.now());
        order.setPaymentMethod(1);  // 模拟支付方式
        orderMapper.updateById(order);
        
        // 从延迟队列中移除（已支付，不需要自动取消）
        orderCancelService.removeOrderFromDelayQueue(orderNo);
        log.info("订单支付成功: orderNo={}", orderNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long userId, String orderNo) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo);
        Order order = orderMapper.selectOne(wrapper);
        if (order == null) throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        if (!order.getBuyerId().equals(userId)) throw new BusinessException(ErrorCode.FORBIDDEN);
        if (order.getStatus() != 1) throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR);

        order.setStatus(5); // 5-已取消
        order.setCancelTime(LocalDateTime.now());
        order.setCancelReason("用户主动取消");
        orderMapper.updateById(order);

        // 回滚库存
        String stockKey = RedisKeyConstant.getProductStockKey(order.getProductId());
        redisUtil.rollbackStock(stockKey, order.getQuantity());
        productMapper.rollbackStock(order.getProductId(), order.getQuantity());
        orderCancelService.removeOrderFromDelayQueue(orderNo);
    }

    @Override
    public Order getOrderByNo(Long userId, String orderNo) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo);
        Order order = orderMapper.selectOne(wrapper);
        if (order == null) throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId))
            throw new BusinessException(ErrorCode.FORBIDDEN);
        return order;
    }

    @Override
    public com.market.common.result.PageResult<Order> getMyOrders(Long userId, Integer status, Integer page, Integer size) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Order> p =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getBuyerId, userId)
                .orderByDesc(Order::getCreatedAt);
        if (status != null && status != 0) wrapper.eq(Order::getStatus, status);
        com.baomidou.mybatisplus.core.metadata.IPage<Order> result = orderMapper.selectPage(p, wrapper);
        return new com.market.common.result.PageResult<>(
                result.getTotal(), (int) result.getCurrent(), (int) result.getSize(), result.getRecords());
    }
}
