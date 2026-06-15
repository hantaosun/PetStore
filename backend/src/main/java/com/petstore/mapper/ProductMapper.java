package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petstore.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品 Mapper
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    /**
     * 全文搜索商品（按名称或描述），支持分类过滤
     */
    IPage<Product> searchByKeywordAndCategory(IPage<Product> page,
            @Param("keyword") String keyword,
            @Param("category") String category);

    /**
     * 根据分类ID查询商品列表（分页）
     */
    IPage<Product> findByCategory(IPage<Product> page, @Param("category") String category);
}
