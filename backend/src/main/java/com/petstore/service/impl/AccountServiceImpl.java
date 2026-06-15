package com.petstore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import org.springframework.security.crypto.password.PasswordEncoder;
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
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserInfoVO getAccount(Integer accountId) {
        Account account = accountMapper.selectById(accountId);
        if (account == null) {
            throw BusinessException.notFound("用户");
        }
        return UserInfoVO.from(account);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserInfoVO updateAccount(Integer accountId, UpdateAccountDTO dto) {
        Account account = accountMapper.selectById(accountId);
        if (account == null) {
            throw BusinessException.notFound("用户");
        }
        // 只更新非空字段
        if (dto.getNickname() != null) account.setNickname(dto.getNickname());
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
        log.info("用户 [{}] 更新账户信息成功", accountId);
        return UserInfoVO.from(account);
    }

    @Override
    public Profile getProfile(Integer accountId) {
        Profile profile = profileMapper.selectById(accountId);
        if (profile == null) {
            // 如果没有偏好数据，返回默认值
            Profile defaultProfile = new Profile();
            defaultProfile.setAccountId(accountId);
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
    public Profile updateProfile(Integer accountId, UpdateProfileDTO dto) {
        Profile profile = profileMapper.selectById(accountId);
        if (profile == null) {
            // 不存在则创建
            profile = new Profile();
            profile.setAccountId(accountId);
            profile.setLangpref(dto.getLangpref() != null ? dto.getLangpref() : "chinese");
            profile.setFavcategory(dto.getFavcategory() != null ? dto.getFavcategory() : "DOGS");
            profile.setMylistopt(dto.getMylistopt() != null ? (dto.getMylistopt() ? 1 : 0) : 1);
            profile.setBanneropt(dto.getBanneropt() != null ? (dto.getBanneropt() ? 1 : 0) : 1);
            profileMapper.insert(profile);
        } else {
            if (dto.getLangpref() != null) profile.setLangpref(dto.getLangpref());
            if (dto.getFavcategory() != null) profile.setFavcategory(dto.getFavcategory());
            if (dto.getMylistopt() != null) profile.setMylistopt(dto.getMylistopt() ? 1 : 0);
            if (dto.getBanneropt() != null) profile.setBanneropt(dto.getBanneropt() ? 1 : 0);
            profileMapper.updateById(profile);
        }
        log.info("用户 [{}] 更新偏好设置成功", accountId);
        return profile;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Integer accountId, ChangePasswordDTO dto) {
        Signon signon = signonMapper.selectById(accountId);
        if (signon == null) {
            throw BusinessException.notFound("登录信息");
        }
        // 验证旧密码
        if (!passwordEncoder.matches(dto.getOldPassword(), signon.getPassword())) {
            throw new BusinessException(400, "当前密码不正确");
        }
        // 更新新密码（BCrypt 编码）
        signon.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        signonMapper.updateById(signon);
        log.info("用户 [{}] 修改密码成功", accountId);
    }

    @Override
    public void updateAvatar(Integer accountId, String avatarUrl) {
        Account account = accountMapper.selectById(accountId);
        if (account == null) throw BusinessException.notFound("用户");
        account.setAvatarUrl(avatarUrl);
        accountMapper.updateById(account);
    }
}
