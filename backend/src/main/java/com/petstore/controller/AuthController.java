package com.petstore.controller;

import com.petstore.common.Result;
import com.petstore.dto.LoginDTO;
import com.petstore.dto.RegisterDTO;
import com.petstore.security.UserContext;
import com.petstore.service.AuthService;
import com.petstore.vo.LoginVO;
import com.petstore.vo.UserInfoVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 * 处理登录、注册、登出、获取当前用户等认证相关接口
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * 用户登录
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        LoginVO vo = authService.login(dto);
        return Result.success("登录成功", vo);
    }

    /**
     * 用户注册
     * POST /api/auth/register
     */
    @PostMapping("/register")
    public Result<LoginVO> register(@Valid @RequestBody RegisterDTO dto) {
        LoginVO vo = authService.register(dto);
        return Result.success("注册成功", vo);
    }

    /**
     * 获取当前登录用户信息（需要 JWT Token）
     * GET /api/auth/me
     */
    @GetMapping("/me")
    public Result<UserInfoVO> getCurrentUser() {
        String userId = UserContext.get();
        UserInfoVO vo = authService.getCurrentUser(userId);
        return Result.success(vo);
    }

    /**
     * 登出（客户端清除 Token 即可，服务端此接口作为钩子预留）
     * POST /api/auth/logout
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        // JWT 是无状态的，登出操作由客户端删除 Token 实现
        // 如需黑名单机制，可在此处将 Token 加入 Redis 黑名单
        return Result.success("已退出登录", null);
    }
}
