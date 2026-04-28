package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petstore.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 商品 Mapper
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    /**
     * 全文搜索商品（按名称或描述）
     */
    @Select("SELECT * FROM product WHERE name LIKE CONCAT('%', #{keyword}, '%') " +
            "OR descn LIKE CONCAT('%', #{keyword}, '%')")
    IPage<Product> searchByKeyword(IPage<Product> page, @Param("keyword") String keyword);
}
