package com.market.module.user.controller;

import com.market.common.result.Result;
import com.market.module.user.dto.LoginDTO;
import com.market.module.user.dto.LoginVO;
import com.market.module.user.dto.RegisterDTO;
import com.market.module.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /**
     * 注册
     */
    @PostMapping("/register")
    public Result<String> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return Result.success("注册成功", "注册成功");
    }

    /**
     * 登录
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        LoginVO vo = userService.login(dto);
        return Result.success("登录成功", vo);
    }

    /**
     * 登出（客户端清除 token 即可）
     */
    @PostMapping("/logout")
    public Result<String> logout() {
        return Result.success("退出成功", "退出成功");
    }
}
