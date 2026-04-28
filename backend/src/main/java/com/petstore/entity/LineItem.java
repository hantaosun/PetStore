package com.petstore.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单明细实体
 * 对应数据库表：lineitem
 * 复合主键：(orderid, linenum)
 */
@Data
@TableName("lineitem")
public class LineItem {

    /** 订单ID（复合主键之一，外键 → orders.orderid） */
    @TableId
    private Integer orderid;

    /** 行号（从1开始递增，复合主键之一） */
    private Integer linenum;

    /** 规格ID（外键 → item.itemid） */
    private String itemid;

    /** 购买数量 */
    private Integer quantity;

    /** 下单时单价（下单时的快照价格） */
    private BigDecimal unitprice;
}
