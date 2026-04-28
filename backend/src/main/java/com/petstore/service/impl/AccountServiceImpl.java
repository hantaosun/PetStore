package com.petstore.service.impl;

import com.petstore.common.exception.BusinessException;
import com.petstore.dto.ChangePasswordDTO;
import com.petstore.dto.UpdateAccountDTO;
import com.petstore.dto.UpdateProfileDTO;
import com.petstore.entity.Account;
import com.petstore.entity.Profile;
import com.petstore.entity.Signon;
import com.petstore.mapper.AccountMapper;
import com.petstore.mapper.ProfileMapper;
import com.petstore.mapper.SignonMapper;
import com.petstore.service.AccountService;
import com.petstore.vo.UserInfoVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 账户服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountMapper accountMapper;
    private final ProfileMapper profileMapper;
    private final SignonMapper signonMapper;

    @Override
    public UserInfoVO getAccount(String userId) {
        Account account = accountMapper.selectById(userId);
        if (account == null) {
            throw BusinessException.notFound("用户");
        }
        return UserInfoVO.from(account);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserInfoVO updateAccount(String userId, UpdateAccountDTO dto) {
        Account account = accountMapper.selectById(userId);
        if (account == null) {
            throw BusinessException.notFound("用户");
        }
        // 只更新非空字段
        if (dto.getEmail() != null) account.setEmail(dto.getEmail());
        if (dto.getFirstname() != null) account.setFirstname(dto.getFirstname());
        if (dto.getLastname() != null) account.setLastname(dto.getLastname());
        if (dto.getPhone() != null) account.setPhone(dto.getPhone());
        if (dto.getAddr1() != null) account.setAddr1(dto.getAddr1());
        if (dto.getAddr2() != null) account.setAddr2(dto.getAddr2());
        if (dto.getCity() != null) account.setCity(dto.getCity());
        if (dto.getState() != null) account.setState(dto.getState());
        if (dto.getZip() != null) account.setZip(dto.getZip());
        if (dto.getCountry() != null) account.setCountry(dto.getCountry());

        accountMapper.updateById(account);
        log.info("用户 [{}] 更新账户信息成功", userId);
        return UserInfoVO.from(account);
    }

    @Override
    public Profile getProfile(String userId) {
        Profile profile = profileMapper.selectById(userId);
        if (profile == null) {
            // 如果没有偏好数据，返回默认值
            Profile defaultProfile = new Profile();
            defaultProfile.setUserid(userId);
            defaultProfile.setLangpref("chinese");
            defaultProfile.setFavcategory("DOGS");
            defaultProfile.setMylistopt(1);
            defaultProfile.setBanneropt(1);
            return defaultProfile;
        }
        return profile;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Profile updateProfile(String userId, UpdateProfileDTO dto) {
        Profile profile = profileMapper.selectById(userId);
        if (profile == null) {
            // 不存在则创建
            profile = new Profile();
            profile.setUserid(userId);
            profile.setLangpref(dto.getLangpref() != null ? dto.getLangpref() : "chinese");
            profile.setFavcategory(dto.getFavcategory() != null ? dto.getFavcategory() : "DOGS");
            profile.setMylistopt(dto.getMylistopt() != null ? dto.getMylistopt() : 1);
            profile.setBanneropt(dto.getBanneropt() != null ? dto.getBanneropt() : 1);
            profileMapper.insert(profile);
        } else {
            if (dto.getLangpref() != null) profile.setLangpref(dto.getLangpref());
            if (dto.getFavcategory() != null) profile.setFavcategory(dto.getFavcategory());
            if (dto.getMylistopt() != null) profile.setMylistopt(dto.getMylistopt());
            if (dto.getBanneropt() != null) profile.setBanneropt(dto.getBanneropt());
            profileMapper.updateById(profile);
        }
        log.info("用户 [{}] 更新偏好设置成功", userId);
        return profile;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(String userId, ChangePasswordDTO dto) {
        Signon signon = signonMapper.selectById(userId);
        if (signon == null) {
            throw BusinessException.notFound("登录信息");
        }
        // 验证旧密码
        if (!signon.getPassword().equals(dto.getOldPassword())) {
            throw new BusinessException(400, "当前密码不正确");
        }
        // 更新新密码
        signon.setPassword(dto.getNewPassword());
        signonMapper.updateById(signon);
        log.info("用户 [{}] 修改密码成功", userId);
    }
}
