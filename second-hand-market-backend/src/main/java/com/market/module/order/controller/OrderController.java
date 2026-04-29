package com.market.module.order.controller;

import com.market.common.result.PageResult;
import com.market.common.result.Result;
import com.market.common.utils.JwtUtil;
import com.market.module.order.dto.CreateOrderDTO;
import com.market.module.order.entity.Order;
import com.market.module.order.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final JwtUtil jwtUtil;

    private Long getUserId(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (!StringUtils.hasText(auth) || !auth.startsWith("Bearer ")) return 1L;
        Long uid = jwtUtil.getUserIdFromToken(auth.substring(7));
        return uid != null ? uid : 1L;
    }

    @PostMapping
    public Result<Order> createOrder(@Valid @RequestBody CreateOrderDTO dto, HttpServletRequest request) {
        Long userId = getUserId(request);
        return Result.success("订单创建成功", orderService.createOrder(userId, dto));
    }

    @PutMapping("/{orderNo}/pay")
    public Result<String> payOrder(@PathVariable String orderNo, HttpServletRequest request) {
        orderService.payOrder(getUserId(request), orderNo);
        return Result.success("支付成功", "支付成功");
    }

    @PutMapping("/{orderNo}/cancel")
    public Result<String> cancelOrder(@PathVariable String orderNo, HttpServletRequest request) {
        orderService.cancelOrder(getUserId(request), orderNo);
        return Result.success("取消成功", "取消成功");
    }

    @GetMapping("/{orderNo}")
    public Result<Order> getOrder(@PathVariable String orderNo, HttpServletRequest request) {
        return Result.success(orderService.getOrderByNo(getUserId(request), orderNo));
    }

    @GetMapping
    public Result<PageResult<Order>> getMyOrders(
            @RequestParam(defaultValue = "0") Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        return Result.success(orderService.getMyOrders(getUserId(request), status, page, size));
    }
}
