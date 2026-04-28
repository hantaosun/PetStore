package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petstore.entity.Inventory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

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
     * @return 影响行数
     */
    @Update("UPDATE inventory SET qty = qty - #{quantity} " +
            "WHERE itemid = #{itemid} AND qty >= #{quantity}")
    int decreaseInventory(@Param("itemid") String itemid, @Param("quantity") int quantity);

    /**
     * 增加库存（退货时调用）
     */
    @Update("UPDATE inventory SET qty = qty + #{quantity} WHERE itemid = #{itemid}")
    int increaseInventory(@Param("itemid") String itemid, @Param("quantity") int quantity);
}
