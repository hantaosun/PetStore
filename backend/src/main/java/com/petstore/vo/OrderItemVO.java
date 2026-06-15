package com.petstore.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单商品明细 VO（含商品名称信息）
 */
@Data
public class OrderItemVO {

    private Integer orderid;
    private Integer linenum;

    /** 规格ID */
    private String itemid;

    /** 商品ID */
    private String productid;

    /** 商品名称 */
    private String name;

    /** 规格属性 */
    private String attr1;

    /** 购买数量 */
    private Integer quantity;

    /** 下单时单价 */
    private BigDecimal unitprice;

    /** 商品图片URL */
    private String image;

    /** 商品描述（仅用于内部图片提取，不会序列化给前端） */
    private String descn;
}
