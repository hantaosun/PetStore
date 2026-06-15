package com.petstore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petstore.common.exception.BusinessException;
import com.petstore.dto.LoginDTO;
import com.petstore.dto.RegisterDTO;
import com.petstore.entity.Account;
import com.petstore.entity.PasswordResetToken;
import com.petstore.entity.Profile;
import com.petstore.entity.Signon;
import com.petstore.mapper.AccountMapper;
import com.petstore.mapper.PasswordResetTokenMapper;
import com.petstore.mapper.ProfileMapper;
import com.petstore.mapper.SignonMapper;
import com.petstore.security.JwtUtil;
import com.petstore.service.AuthService;
import com.petstore.vo.LoginVO;
import com.petstore.vo.UserInfoVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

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
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetTokenMapper resetTokenMapper;
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String mailFrom;

    @Override
    public LoginVO login(LoginDTO dto) {
        // 1. 根据用户名查找账户
        Account account = accountMapper.selectOne(
                new LambdaQueryWrapper<Account>().eq(Account::getUsername, dto.getUsername()));
        if (account == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        // 2. 验证登录凭证
        Signon signon = signonMapper.selectById(account.getId());
        if (signon == null || !passwordEncoder.matches(dto.getPassword(), signon.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        // 3. 生成 JWT Token
        String token = jwtUtil.generateToken(account.getId(), account.getUsername());

        log.info("用户 [{}] 登录成功", account.getUsername());
        return new LoginVO(token, UserInfoVO.from(account));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO register(RegisterDTO dto) {
        // 1. 检查用户名是否已存在
        Account existing = accountMapper.selectOne(
                new LambdaQueryWrapper<Account>().eq(Account::getUsername, dto.getUsername()));
        if (existing != null) {
            throw new BusinessException(400, "用户名 '" + dto.getUsername() + "' 已存在，请换一个");
        }

        // 2. 创建账户信息（先插入获取自增ID）
        Account account = new Account();
        account.setUsername(dto.getUsername());
        account.setEmail(dto.getEmail());
        account.setNickname(dto.getNickname());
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

        // 3. 创建登录凭证（使用 account.id）
        Signon signon = new Signon();
        signon.setAccountId(account.getId());
        signon.setPassword(passwordEncoder.encode(dto.getPassword()));
        signonMapper.insert(signon);

        // 4. 创建用户偏好
        Profile profile = new Profile();
        profile.setAccountId(account.getId());
        profile.setLangpref(dto.getLangpref() != null ? dto.getLangpref() : "chinese");
        profile.setFavcategory(dto.getFavcategory() != null ? dto.getFavcategory() : "DOGS");
        profile.setMylistopt(dto.getMylistopt() != null ? (dto.getMylistopt() ? 1 : 0) : 1);
        profile.setBanneropt(dto.getBanneropt() != null ? (dto.getBanneropt() ? 1 : 0) : 1);
        profileMapper.insert(profile);

        // 5. 自动登录：生成 Token
        String token = jwtUtil.generateToken(account.getId(), account.getUsername());

        log.info("新用户 [{}] 注册成功", dto.getUsername());
        return new LoginVO(token, UserInfoVO.from(account));
    }

    @Override
    public UserInfoVO getCurrentUser(Integer accountId) {
        Account account = accountMapper.selectById(accountId);
        if (account == null) {
            throw BusinessException.notFound("用户");
        }
        return UserInfoVO.from(account);
    }

    // 密码重置验证码暂存（内存存储，服务重启后丢失；生产环境应迁移至 Redis 并设置过期时间）
    private final Map<Integer, String> resetCodes = new ConcurrentHashMap<>();

    @Override
    public void sendResetToken(String username, String email) {
        Account account = accountMapper.selectOne(
                new LambdaQueryWrapper<Account>().eq(Account::getUsername, username));
        if (account == null || !email.equals(account.getEmail())) {
            throw new BusinessException(400, "用户名与邮箱不匹配");
        }

        // 生成 6 位验证码
        String code = String.format("%06d", (int)(Math.random() * 1000000));
        resetCodes.put(account.getId(), code);

        // 发送邮件
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(mailFrom);
            message.setTo(account.getEmail());
            message.setSubject("Donkey's PetStore 密码重置");
            message.setText("您好 " + account.getUsername() + "，\n\n"
                    + "您的密码重置验证码是：" + code + "\n"
                    + "请在重置密码页面输入该验证码和新密码。\n"
                    + "如果您没有请求重置密码，请忽略此邮件。\n\n"
                    + "Donkey's PetStore 团队");
            mailSender.send(message);
            log.info("密码重置验证码已发送至邮箱: {}", account.getEmail());
        } catch (Exception e) {
            resetCodes.remove(account.getId());
            log.error("邮件发送失败: {}", e.getMessage());
            throw new BusinessException(500, "邮件发送失败，请稍后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(String code, String newPassword) {
        // 找到对应的 accountId
        Integer accountId = null;
        for (Map.Entry<Integer, String> entry : resetCodes.entrySet()) {
            if (entry.getValue().equals(code)) {
                accountId = entry.getKey();
                break;
            }
        }
        if (accountId == null) {
            throw new BusinessException(400, "验证码错误或已过期");
        }

        Signon signon = signonMapper.selectById(accountId);
        if (signon == null) {
            throw BusinessException.notFound("用户");
        }
        signon.setPassword(passwordEncoder.encode(newPassword));
        signonMapper.updateById(signon);

        resetCodes.remove(accountId);
        log.info("用户 [{}] 密码重置成功", accountId);
    }

    // 邮箱验证码暂存（内存存储，服务重启后丢失；生产环境应迁移至 Redis）
    private final Map<Integer, String> emailCodes = new ConcurrentHashMap<>();

    @Override
    public String sendVerifyEmail(Integer accountId) {
        Account account = accountMapper.selectById(accountId);
        if (account == null) throw BusinessException.notFound("用户");
        String code = String.format("%06d", (int)(Math.random() * 1000000));
        emailCodes.put(accountId, code);

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(mailFrom);
            message.setTo(account.getEmail());
            message.setSubject("Donkey's PetStore 邮箱验证");
            message.setText("您好 " + account.getUsername() + "，\n\n"
                    + "您的邮箱验证码是：" + code + "\n"
                    + "请在个人中心输入该验证码完成邮箱验证。\n\n"
                    + "Donkey's PetStore 团队");
            mailSender.send(message);
        } catch (Exception e) {
            log.error("验证邮件发送失败: {}", e.getMessage());
        }
        return code;
    }

    @Override
    public void verifyEmail(Integer accountId, String code) {
        String expected = emailCodes.get(accountId);
        if (expected == null) throw new BusinessException(400, "请先发送验证码");
        if (!expected.equals(code)) throw new BusinessException(400, "验证码错误");
        emailCodes.remove(accountId);
        Account account = accountMapper.selectById(accountId);
        if (account != null) {
            account.setEmailVerified(1);
            accountMapper.updateById(account);
        }
    }
}
