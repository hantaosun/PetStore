package com.petstore.controller;

import com.petstore.common.Result;
import com.petstore.dto.LoginDTO;
import com.petstore.dto.RegisterDTO;
import com.petstore.security.JwtUtil;
import com.petstore.security.UserContext;
import com.petstore.service.AuthService;
import com.petstore.vo.LoginVO;
import com.petstore.vo.UserInfoVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器
 * 处理登录、注册、登出、获取当前用户等认证相关接口
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;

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
        Integer accountId = UserContext.get();
        UserInfoVO vo = authService.getCurrentUser(accountId);
        return Result.success(vo);
    }

    /**
     * 登出（将 Token 加入黑名单）
     * POST /api/auth/logout
     */
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            jwtUtil.blacklistToken(token);
        }
        return Result.success("已退出登录", null);
    }

    /**
     * 忘记密码 — 发送重置令牌（模拟：令牌打印在控制台日志）
     * POST /api/auth/forgot-password
     */
    @PostMapping("/forgot-password")
    public Result<Void> forgotPassword(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String email = body.get("email");
        authService.sendResetToken(username, email);
        return Result.success("重置链接已发送（请在控制台查看令牌）", null);
    }

    /**
     * 重置密码
     * POST /api/auth/reset-password
     */
    @PostMapping("/reset-password")
    public Result<Void> resetPassword(@RequestBody Map<String, String> body) {
        String code = body.get("code");
        String newPassword = body.get("newPassword");
        authService.resetPassword(code, newPassword);
        return Result.success("密码已重置，请使用新密码登录", null);
    }

    /**
     * 发送邮箱验证码（模拟）
     * POST /api/auth/send-verify-email
     */
    @PostMapping("/send-verify-email")
    public Result<Void> sendVerifyEmail() {
        Integer accountId = UserContext.get();
        String code = authService.sendVerifyEmail(accountId);
        return Result.success("验证码已发送至您的邮箱", null);
    }

    /**
     * 验证邮箱
     * POST /api/auth/verify-email
     */
    @PostMapping("/verify-email")
    public Result<Void> verifyEmail(@RequestBody Map<String, String> body) {
        Integer accountId = UserContext.get();
        String code = body.get("code");
        authService.verifyEmail(accountId, code);
        return Result.success("邮箱验证成功", null);
    }
}
