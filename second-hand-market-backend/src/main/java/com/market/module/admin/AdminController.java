package com.market.module.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.market.common.exception.BusinessException;
import com.market.common.exception.ErrorCode;
import com.market.common.result.PageResult;
import com.market.common.result.Result;
import com.market.common.utils.JwtUtil;
import com.market.module.order.entity.Order;
import com.market.module.order.mapper.OrderMapper;
import com.market.module.product.entity.Product;
import com.market.module.product.mapper.ProductMapper;
import com.market.module.user.entity.User;
import com.market.module.user.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserMapper userMapper;
    private final ProductMapper productMapper;
    private final OrderMapper orderMapper;
    private final JwtUtil jwtUtil;

    /** 校验管理员权限 */
    private void checkAdmin(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (!StringUtils.hasText(auth) || !auth.startsWith("Bearer ")) throw new BusinessException(ErrorCode.UNAUTHORIZED);
        Long uid = jwtUtil.getUserIdFromToken(auth.substring(7));
        if (uid == null) throw new BusinessException(ErrorCode.UNAUTHORIZED);
        User user = userMapper.selectById(uid);
        if (user == null || user.getRole() == null || user.getRole() != 1) throw new BusinessException(ErrorCode.FORBIDDEN);
    }

    /** 统计概览 */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats(HttpServletRequest request) {
        checkAdmin(request);
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getDeleted, 0)));
        stats.put("totalProducts", productMapper.selectCount(new LambdaQueryWrapper<Product>().eq(Product::getDeleted, 0)));
        stats.put("onSaleProducts", productMapper.selectCount(new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1).eq(Product::getDeleted, 0)));
        stats.put("totalOrders", orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getDeleted, 0)));
        stats.put("pendingOrders", orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getStatus, 1).eq(Order::getDeleted, 0)));
        stats.put("completedOrders", orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getStatus, 4).eq(Order::getDeleted, 0)));
        return Result.success(stats);
    }

    /** 用户列表 */
    @GetMapping("/users")
    public Result<PageResult<User>> getUsers(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            HttpServletRequest request) {
        checkAdmin(request);
        Page<User> p = new Page<>(page, size);
        LambdaQueryWrapper<User> w = new LambdaQueryWrapper<User>().eq(User::getDeleted, 0).orderByDesc(User::getCreatedAt);
        if (StringUtils.hasText(keyword))
            w.like(User::getUsername, keyword).or().like(User::getNickname, keyword);
        var result = userMapper.selectPage(p, w);
        // 隐藏密码
        result.getRecords().forEach(u -> u.setPassword("***"));
        return Result.success(new PageResult<>(result.getTotal(), (int) result.getCurrent(), (int) result.getSize(), result.getRecords()));
    }

    /** 禁用/启用用户 */
    @PutMapping("/users/{id}/status")
    public Result<String> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Object> body,
                                            HttpServletRequest request) {
        checkAdmin(request);
        User user = userMapper.selectById(id);
        if (user == null) throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        user.setStatus((Integer) body.get("status"));
        userMapper.updateById(user);
        return Result.success("操作成功", "操作成功");
    }

    /** 商品列表 */
    @GetMapping("/products")
    public Result<PageResult<Product>> getProducts(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        checkAdmin(request);
        Page<Product> p = new Page<>(page, size);
        LambdaQueryWrapper<Product> w = new LambdaQueryWrapper<Product>().eq(Product::getDeleted, 0).orderByDesc(Product::getCreatedAt);
        if (StringUtils.hasText(keyword)) w.like(Product::getTitle, keyword);
        if (status != null) w.eq(Product::getStatus, status);
        var result = productMapper.selectPage(p, w);
        return Result.success(new PageResult<>(result.getTotal(), (int) result.getCurrent(), (int) result.getSize(), result.getRecords()));
    }

    /** 下架/上架商品 */
    @PutMapping("/products/{id}/status")
    public Result<String> updateProductStatus(@PathVariable Long id, @RequestBody Map<String, Object> body,
                                               HttpServletRequest request) {
        checkAdmin(request);
        Product product = productMapper.selectById(id);
        if (product == null) throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        product.setStatus((Integer) body.get("status"));
        product.setUpdatedAt(LocalDateTime.now());
        productMapper.updateById(product);
        return Result.success("操作成功", "操作成功");
    }

    /** 删除商品 */
    @DeleteMapping("/products/{id}")
    public Result<String> deleteProduct(@PathVariable Long id, HttpServletRequest request) {
        checkAdmin(request);
        productMapper.deleteById(id);
        return Result.success("删除成功", "删除成功");
    }

    /** 订单列表 */
    @GetMapping("/orders")
    public Result<PageResult<Order>> getOrders(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        checkAdmin(request);
        Page<Order> p = new Page<>(page, size);
        LambdaQueryWrapper<Order> w = new LambdaQueryWrapper<Order>().eq(Order::getDeleted, 0).orderByDesc(Order::getCreatedAt);
        if (status != null && status != 0) w.eq(Order::getStatus, status);
        var result = orderMapper.selectPage(p, w);
        return Result.success(new PageResult<>(result.getTotal(), (int) result.getCurrent(), (int) result.getSize(), result.getRecords()));
    }
}
