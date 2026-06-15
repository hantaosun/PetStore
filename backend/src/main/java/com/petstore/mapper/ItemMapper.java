package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petstore.entity.Item;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品规格 Mapper
 */
@Mapper
public interface ItemMapper extends BaseMapper<Item> {

    /**
     * 根据商品ID查询所有在售规格（含库存）
     */
    List<Item> findByProductIdWithInventory(@Param("productid") String productid);

    /**
     * 根据供应商ID查询规格列表
     */
    List<Item> findBySupplier(@Param("supplier") Integer supplier);
}
