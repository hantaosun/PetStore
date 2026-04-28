package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petstore.entity.Signon;
import org.apache.ibatis.annotations.Mapper;

/**
 * 登录凭证 Mapper
 */
@Mapper
public interface SignonMapper extends BaseMapper<Signon> {
}
