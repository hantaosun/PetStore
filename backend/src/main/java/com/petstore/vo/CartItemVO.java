package com.petstore.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 购物车商品项 VO
 * 用于在 CartService 内存中存储购物车数据
 */
@Data
public class CartItemVO {

    /** 规格ID */
    private String itemid;

    /** 商品ID */
    private String productid;

    /** 商品名称 */
    private String productName;

    /** 规格描述（如 Adult Male, Spotted 等） */
    private String attr1;

    /** 展示名称（商品名 + 规格） */
    private String name;

    /** 单价 */
    private BigDecimal listprice;

    /** 购买数量 */
    private Integer quantity;

    /** 商品图片URL */
    private String image;
}
