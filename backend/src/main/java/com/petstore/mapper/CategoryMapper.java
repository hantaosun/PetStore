package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petstore.entity.Category;
import org.apache.ibatis.annotations.Mapper;

/**
 * 宠物分类 Mapper
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
