package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petstore.entity.Signon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 登录凭证 Mapper
 */
@Mapper
public interface SignonMapper extends BaseMapper<Signon> {

    /**
     * 分页搜索登录凭证（支持用户名模糊搜索）
     */
    IPage<Signon> searchSignons(IPage<Signon> page, @Param("keyword") String keyword);
}
