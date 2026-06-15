package com.petstore.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品规格（SKU）实体
 * 对应数据库表：item
 * 一个商品（Product）下的具体可购买规格
 */
@Data
@TableName("item")
public class Item {

    /** 规格ID（如 EST-1, EST-2） */
    @TableId
    private String itemid;

    /** 所属商品ID（外键 → product.productid） */
    private String productid;

    /** 列表价格（售价） */
    private BigDecimal listprice;

    /** 单位成本（进价） */
    private BigDecimal unitcost;

    /** 供应商ID（外键 → supplier.suppid） */
    private Integer supplier;

    /** 状态（P=在售, OL=下架） */
    private String status;

    /** 规格属性1（如 Large/Small/Adult Male/Spotted 等） */
    private String attr1;

    /** 规格属性2（预留） */
    private String attr2;

    /** 规格属性3（预留） */
    private String attr3;

    /** 规格属性4（预留） */
    private String attr4;

    /** 规格属性5（预留） */
    private String attr5;

    /** 促销价格（NULL=无促销） */
    private BigDecimal discountPrice;

    /** 当前库存数量。非数据库字段，用于 LEFT JOIN inventory 时填充，避免再查一次库存表产生 N+1 问题。 */
    @TableField(exist = false)
    private Integer inventory;
}
