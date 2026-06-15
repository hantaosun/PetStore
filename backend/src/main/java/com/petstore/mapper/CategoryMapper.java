package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petstore.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 宠物分类 Mapper
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    /**
     * 根据名称精确查找分类
     */
    Category findByName(@Param("name") String name);

    /**
     * 分页搜索分类（支持 catid/name/descn 模糊搜索）
     */
    IPage<Category> searchCategories(IPage<Category> page, @Param("keyword") String keyword);
}
