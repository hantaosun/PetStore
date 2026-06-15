package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petstore.entity.Bannerdata;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 分类横幅 Mapper
 */
@Mapper
public interface BannerdataMapper extends BaseMapper<Bannerdata> {

    /**
     * 批量查询指定分类的横幅信息
     */
    List<Bannerdata> findByFavCategories(@Param("categories") List<String> categories);
}
