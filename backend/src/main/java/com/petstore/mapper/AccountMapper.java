package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petstore.entity.Account;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户账户 Mapper
 */
@Mapper
public interface AccountMapper extends BaseMapper<Account> {

    /**
     * 根据邮箱查找账户
     */
    Account findByEmail(@Param("email") String email);

    /**
     * 关键词搜索账户（支持 userid/email/名字模糊搜索）
     */
    IPage<Account> searchAccounts(IPage<Account> page, @Param("keyword") String keyword);
}
