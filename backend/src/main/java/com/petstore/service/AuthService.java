package com.petstore.service;

import com.petstore.dto.LoginDTO;
import com.petstore.dto.RegisterDTO;
import com.petstore.vo.LoginVO;
import com.petstore.vo.UserInfoVO;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 用户登录
     *
     * @param dto 登录请求（用户名 + 密码）
     * @return 登录成功响应（Token + 用户信息）
     */
    LoginVO login(LoginDTO dto);

    /**
     * 用户注册
     *
     * @param dto 注册信息
     * @return 注册并自动登录的响应
     */
    LoginVO register(RegisterDTO dto);

    /**
     * 获取当前登录用户信息
     *
     * @param accountId 当前用户ID
     * @return 用户信息
     */
    UserInfoVO getCurrentUser(Integer accountId);

    void sendResetToken(String username, String email);

    void resetPassword(String code, String newPassword);

    String sendVerifyEmail(Integer accountId);

    void verifyEmail(Integer accountId, String code);
}
