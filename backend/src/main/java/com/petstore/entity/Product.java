package com.petstore.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 宠物商品实体
 * 对应数据库表：product
 * 一个商品（Product）下有多个规格（Item）
 */
@Data
@TableName("product")
public class Product {

    /** 商品ID（如 FI-SW-01, K9-BD-01） */
    @TableId
    private String productid;

    /** 所属分类ID（外键 → category.catid） */
    private String category;

    /** 商品名称 */
    private String name;

    /** 商品描述（含图片HTML标签和文字描述） */
    private String descn;
}
