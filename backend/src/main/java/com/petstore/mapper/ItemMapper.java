package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petstore.entity.Item;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 商品规格 Mapper
 */
@Mapper
public interface ItemMapper extends BaseMapper<Item> {

    /**
     * 根据商品ID查询所有规格列表
     */
    @Select("SELECT i.*, inv.qty AS inventory FROM item i " +
            "LEFT JOIN inventory inv ON i.itemid = inv.itemid " +
            "WHERE i.productid = #{productid}")
    List<Item> findByProductIdWithInventory(@Param("productid") String productid);
}
