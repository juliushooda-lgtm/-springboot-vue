package com.market.module.order.service;

import com.market.common.result.PageResult;
import com.market.module.order.dto.CreateOrderDTO;
import com.market.module.order.entity.Order;

public interface OrderService {
    Order createOrder(Long userId, CreateOrderDTO dto);
    void payOrder(Long userId, String orderNo);
    void cancelOrder(Long userId, String orderNo);
    Order getOrderByNo(Long userId, String orderNo);
    PageResult<Order> getMyOrders(Long userId, Integer status, Integer page, Integer size);
}
