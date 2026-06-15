package com.petstore.service;

import com.petstore.dto.ChangePasswordDTO;
import com.petstore.dto.UpdateAccountDTO;
import com.petstore.dto.UpdateProfileDTO;
import com.petstore.entity.Profile;
import com.petstore.vo.UserInfoVO;

/**
 * 账户服务接口
 */
public interface AccountService {

    /**
     * 获取用户账户信息
     */
    UserInfoVO getAccount(Integer accountId);

    /**
     * 更新用户账户信息
     */
    UserInfoVO updateAccount(Integer accountId, UpdateAccountDTO dto);

    /**
     * 获取用户偏好设置
     */
    Profile getProfile(Integer accountId);

    /**
     * 更新用户偏好设置
     */
    Profile updateProfile(Integer accountId, UpdateProfileDTO dto);

    /**
     * 修改密码
     *
     * @param accountId 当前用户ID
     * @param dto       修改密码请求（旧密码 + 新密码）
     */
    void changePassword(Integer accountId, ChangePasswordDTO dto);

    void updateAvatar(Integer accountId, String avatarUrl);
}
