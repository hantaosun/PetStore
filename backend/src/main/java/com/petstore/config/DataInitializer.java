package com.petstore.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petstore.entity.Account;
import com.petstore.entity.Profile;
import com.petstore.entity.Signon;
import com.petstore.mapper.AccountMapper;
import com.petstore.mapper.ProfileMapper;
import com.petstore.mapper.SignonMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 数据初始化器（CommandLineRunner）。
 * 应用每次启动时检查默认用户是否存在，不存在则创建（幂等）。
 * 密码通过 BCrypt 加密存储，明文不落库。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SignonMapper signonMapper;
    private final AccountMapper accountMapper;
    private final ProfileMapper profileMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (accountMapper.selectCount(new LambdaQueryWrapper<Account>().eq(Account::getUsername, "j2ee")) == 0) {
            createUser("j2ee", "j2ee", "j2ee@petstore.com", "John", "Doe",
                    "123 Main St", "Beijing", "Beijing", "100000", "China", "13800138000",
                    "DOGS");
            log.info("默认用户 j2ee 已创建");
        }
        if (accountMapper.selectCount(new LambdaQueryWrapper<Account>().eq(Account::getUsername, "testuser")) == 0) {
            createUser("testuser", "testuser", "test@petstore.com", "Test", "User",
                    "456 Park Ave", "Shanghai", "Shanghai", "200000", "China", "13900139000",
                    "FISH");
            log.info("默认用户 testuser 已创建");
        }
        if (accountMapper.selectCount(new LambdaQueryWrapper<Account>().eq(Account::getUsername, "ACID")) == 0) {
            createUser("ACID", "ACID", "acid@petstore.com", "Alice", "Cooper",
                    "789 Oak Ave", "Shanghai", "Shanghai", "200000", "China", "13900139001",
                    "CATS");
            log.info("默认用户 ACID 已创建");
        }
    }

    private void createUser(String username, String password, String email,
                            String firstname, String lastname,
                            String addr1, String city, String state,
                            String zip, String country, String phone,
                            String favCategory) {
        // 1. 创建账户（获取自增ID）
        Account account = new Account();
        account.setUsername(username);
        account.setEmail(email);
        account.setFirstname(firstname);
        account.setLastname(lastname);
        account.setStatus("OK");
        account.setAddr1(addr1);
        account.setAddr2("");
        account.setCity(city);
        account.setState(state);
        account.setZip(zip);
        account.setCountry(country);
        account.setPhone(phone);
        accountMapper.insert(account);

        // 2. 创建登录凭证（使用 account.id）
        Signon signon = new Signon();
        signon.setAccountId(account.getId());
        signon.setPassword(passwordEncoder.encode(password));
        signonMapper.insert(signon);

        // 3. 创建用户偏好
        Profile profile = new Profile();
        profile.setAccountId(account.getId());
        profile.setLangpref("chinese");
        profile.setFavcategory(favCategory);
        profile.setMylistopt(1);
        profile.setBanneropt(1);
        profileMapper.insert(profile);
    }
}
