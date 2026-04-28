package com.petstore.controller;

import com.petstore.common.Result;
import com.petstore.dto.ChangePasswordDTO;
import com.petstore.dto.UpdateAccountDTO;
import com.petstore.dto.UpdateProfileDTO;
import com.petstore.entity.Profile;
import com.petstore.security.UserContext;
import com.petstore.service.AccountService;
import com.petstore.vo.UserInfoVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 账户控制器
 * 管理用户账户信息、偏好设置和安全信息
 * 所有接口均需要 JWT 认证
 */
@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    /**
     * 获取用户账户信息
     * GET /api/account
     */
    @GetMapping
    public Result<UserInfoVO> getAccount() {
        String userId = UserContext.get();
        return Result.success(accountService.getAccount(userId));
    }

    /**
     * 更新用户账户信息
     * PUT /api/account
     */
    @PutMapping
    public Result<UserInfoVO> updateAccount(@Valid @RequestBody UpdateAccountDTO dto) {
        String userId = UserContext.get();
        return Result.success("账户信息更新成功", accountService.updateAccount(userId, dto));
    }

    /**
     * 获取用户偏好设置
     * GET /api/account/profile
     */
    @GetMapping("/profile")
    public Result<Profile> getProfile() {
        String userId = UserContext.get();
        return Result.success(accountService.getProfile(userId));
    }

    /**
     * 更新用户偏好设置
     * PUT /api/account/profile
     */
    @PutMapping("/profile")
    public Result<Profile> updateProfile(@RequestBody UpdateProfileDTO dto) {
        String userId = UserContext.get();
        return Result.success("偏好设置更新成功", accountService.updateProfile(userId, dto));
    }

    /**
     * 修改密码
     * PUT /api/account/password
     */
    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordDTO dto) {
        String userId = UserContext.get();
        accountService.changePassword(userId, dto);
        return Result.success("密码修改成功", null);
    }
}
