package com.petstore.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
//到货通知实体，目前没用
@Data
@TableName("stock_notification")
public class StockNotification {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer accountId;

    private String itemid;

    private Integer notified;

    private LocalDateTime createdAt;
}
