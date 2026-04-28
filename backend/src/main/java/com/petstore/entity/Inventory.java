package com.petstore.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 库存实体
 * 对应数据库表：inventory
 */
@Data
@TableName("inventory")
public class Inventory {

    /** 规格ID（外键 → item.itemid） */
    @TableId
    private String itemid;

    /** 库存数量 */
    private Integer qty;
}
