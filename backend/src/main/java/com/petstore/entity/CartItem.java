package com.petstore.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 购物车持久化实体
 */
@Data
@TableName("cart_item")
public class CartItem {

    private Integer accountId;

    private String itemid;

    private Integer quantity;

    private LocalDateTime addedDate;
}
