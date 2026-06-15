package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petstore.entity.Inventory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 库存 Mapper
 */
@Mapper
public interface InventoryMapper extends BaseMapper<Inventory> {

    /**
     * 减少库存（购买时调用）
     *
     * @param itemid   规格ID
     * @param quantity 减少数量
     * @return 影响行数（0表示库存不足）
     */
    int decreaseInventory(@Param("itemid") String itemid, @Param("quantity") int quantity);

    /**
     * 增加库存（退货时调用）
     */
    int increaseInventory(@Param("itemid") String itemid, @Param("quantity") int quantity);

    /**
     * 查询库存低于阈值的商品
     */
    List<Inventory> findLowStock(@Param("threshold") int threshold);
}
