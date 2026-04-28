package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petstore.entity.Account;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户账户 Mapper
 */
@Mapper
public interface AccountMapper extends BaseMapper<Account> {
}
