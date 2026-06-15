package com.petstore.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("wishlist")
public class WishlistItem {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer accountId;

    private String productid;

    private LocalDateTime createdAt;
}
