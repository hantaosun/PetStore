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
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.petstore.common.exception.BusinessException;

/**
 * 账户控制器
 * 管理用户账户信息、偏好设置和安全信息
 * 所有接口均需要 JWT 认证
 */
@Slf4j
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
        Integer accountId = UserContext.get();
        return Result.success(accountService.getAccount(accountId));
    }

    /**
     * 更新用户账户信息
     * PUT /api/account
     */
    @PutMapping
    public Result<UserInfoVO> updateAccount(@Valid @RequestBody UpdateAccountDTO dto) {
        Integer accountId = UserContext.get();
        return Result.success("账户信息更新成功", accountService.updateAccount(accountId, dto));
    }

    /**
     * 获取用户偏好设置
     * GET /api/account/profile
     */
    @GetMapping("/profile")
    public Result<Profile> getProfile() {
        Integer accountId = UserContext.get();
        return Result.success(accountService.getProfile(accountId));
    }

    /**
     * 更新用户偏好设置
     * PUT /api/account/profile
     */
    @PutMapping("/profile")
    public Result<Profile> updateProfile(@RequestBody UpdateProfileDTO dto) {
        Integer accountId = UserContext.get();
        return Result.success("偏好设置更新成功", accountService.updateProfile(accountId, dto));
    }

    /**
     * 修改密码
     * PUT /api/account/password
     */
    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordDTO dto) {
        Integer accountId = UserContext.get();
        accountService.changePassword(accountId, dto);
        return Result.success("密码修改成功", null);
    }

    /**
     * 上传头像
     * POST /api/account/avatar
     */
    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        Integer accountId = UserContext.get();
        if (file.isEmpty()) {
            throw new BusinessException(400, "请选择文件");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException(400, "只支持图片文件");
        }
        try {
            String filename = "avatar_" + accountId + "_" + System.currentTimeMillis() + ".jpg";
            // 保存到 static 目录下，Spring Boot 自动对外提供
            String staticDir = System.getProperty("user.dir") + "/uploads/avatars";
            java.io.File dir = new java.io.File(staticDir);
            if (!dir.exists()) dir.mkdirs();
            file.transferTo(new java.io.File(dir, filename));
            String avatarUrl = "/api/avatar/" + filename;
            accountService.updateAvatar(accountId, avatarUrl);
            return Result.success("头像上传成功", avatarUrl);
        } catch (Exception e) {
            log.error("头像上传失败", e);
            throw new BusinessException(500, "头像上传失败: " + e.getMessage());
        }
    }
}
