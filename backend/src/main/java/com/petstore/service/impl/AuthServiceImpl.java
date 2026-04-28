package com.petstore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petstore.common.exception.BusinessException;
import com.petstore.dto.LoginDTO;
import com.petstore.dto.RegisterDTO;
import com.petstore.entity.Account;
import com.petstore.entity.Profile;
import com.petstore.entity.Signon;
import com.petstore.mapper.AccountMapper;
import com.petstore.mapper.ProfileMapper;
import com.petstore.mapper.SignonMapper;
import com.petstore.security.JwtUtil;
import com.petstore.service.AuthService;
import com.petstore.vo.LoginVO;
import com.petstore.vo.UserInfoVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 认证服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AccountMapper accountMapper;
    private final SignonMapper signonMapper;
    private final ProfileMapper profileMapper;
    private final JwtUtil jwtUtil;

    @Override
    public LoginVO login(LoginDTO dto) {
        // 1. 验证登录凭证
        Signon signon = signonMapper.selectById(dto.getUsername());
        if (signon == null || !signon.getPassword().equals(dto.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        // 2. 获取账户信息
        Account account = accountMapper.selectById(dto.getUsername());
        if (account == null) {
            throw new BusinessException(401, "账户信息不存在，请联系管理员");
        }

        // 3. 生成 JWT Token
        String token = jwtUtil.generateToken(dto.getUsername());

        log.info("用户 [{}] 登录成功", dto.getUsername());
        return new LoginVO(token, UserInfoVO.from(account));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO register(RegisterDTO dto) {
        // 1. 检查用户名是否已存在
        if (signonMapper.selectById(dto.getUsername()) != null) {
            throw new BusinessException(400, "用户名 '" + dto.getUsername() + "' 已存在，请换一个");
        }

        // 2. 创建登录凭证
        Signon signon = new Signon();
        signon.setUsername(dto.getUsername());
        signon.setPassword(dto.getPassword());
        signonMapper.insert(signon);

        // 3. 创建账户信息
        Account account = new Account();
        account.setUserid(dto.getUsername());
        account.setEmail(dto.getEmail());
        account.setFirstname(dto.getFirstname());
        account.setLastname(dto.getLastname() != null ? dto.getLastname() : "");
        account.setStatus("OK");
        account.setAddr1(dto.getAddr1());
        account.setAddr2(dto.getAddr2() != null ? dto.getAddr2() : "");
        account.setCity(dto.getCity() != null ? dto.getCity() : "");
        account.setState(dto.getState() != null ? dto.getState() : "");
        account.setZip(dto.getZip() != null ? dto.getZip() : "");
        account.setCountry(dto.getCountry() != null ? dto.getCountry() : "China");
        account.setPhone(dto.getPhone());
        accountMapper.insert(account);

        // 4. 创建用户偏好（如已存在则跳过）
        Profile profile = new Profile();
        profile.setUserid(dto.getUsername());
        profile.setLangpref(dto.getLangpref() != null ? dto.getLangpref() : "chinese");
        profile.setFavcategory(dto.getFavcategory() != null ? dto.getFavcategory() : "DOGS");
        profile.setMylistopt(dto.getMylistopt() != null ? dto.getMylistopt() : 1);
        profile.setBanneropt(dto.getBanneropt() != null ? dto.getBanneropt() : 1);
        profileMapper.insert(profile);

        // 5. 自动登录：生成 Token
        String token = jwtUtil.generateToken(dto.getUsername());

        log.info("新用户 [{}] 注册成功", dto.getUsername());
        return new LoginVO(token, UserInfoVO.from(account));
    }

    @Override
    public UserInfoVO getCurrentUser(String userId) {
        Account account = accountMapper.selectById(userId);
        if (account == null) {
            throw BusinessException.notFound("用户");
        }
        return UserInfoVO.from(account);
    }
}
