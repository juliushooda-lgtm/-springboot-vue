package com.market.module.user.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.market.common.exception.BusinessException;
import com.market.common.exception.ErrorCode;
import com.market.common.result.Result;
import com.market.common.utils.JwtUtil;
import com.market.module.user.entity.User;
import com.market.module.user.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    /** 从请求头解析 userId */
    private Long getUserId(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (!StringUtils.hasText(auth) || !auth.startsWith("Bearer ")) return 1L;
        String token = auth.substring(7);
        Long uid = jwtUtil.getUserIdFromToken(token);
        return uid != null ? uid : 1L;
    }

    /** 获取当前用户信息 */
    @GetMapping("/profile")
    public Result<Map<String, Object>> getProfile(HttpServletRequest request) {
        Long userId = getUserId(request);
        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        return Result.success(toMap(user));
    }

    /** 更新用户信息 */
    @PutMapping("/profile")
    public Result<Map<String, Object>> updateProfile(@RequestBody Map<String, Object> body,
                                                      HttpServletRequest request) {
        Long userId = getUserId(request);
        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException(ErrorCode.USER_NOT_FOUND);

        if (body.containsKey("nickname")) user.setNickname((String) body.get("nickname"));
        if (body.containsKey("avatar"))   user.setAvatar((String) body.get("avatar"));
        if (body.containsKey("phone"))    user.setPhone((String) body.get("phone"));
        if (body.containsKey("gender"))   user.setGender((Integer) body.get("gender"));
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        return Result.success("更新成功", toMap(user));
    }

    /** 获取指定用户公开信息 */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getUserById(@PathVariable Long id) {
        User user = userMapper.selectById(id);
        if (user == null) throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("nickname", user.getNickname());
        map.put("avatar", user.getAvatar());
        map.put("creditScore", user.getCreditScore());
        map.put("createdAt", user.getCreatedAt());
        return Result.success(map);
    }

    private Map<String, Object> toMap(User user) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("nickname", user.getNickname());
        map.put("avatar", user.getAvatar());
        map.put("email", user.getEmail());
        map.put("phone", user.getPhone());
        map.put("gender", user.getGender());
        map.put("creditScore", user.getCreditScore());
        map.put("createdAt", user.getCreatedAt());
        return map;
    }
}
