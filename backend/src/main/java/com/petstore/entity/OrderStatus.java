package com.petstore.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

/**
 * 订单状态实体
 * 对应数据库表：orderstatus
 * 复合主键：(orderid, linenum)
 */
@Data
@TableName("orderstatus")
public class OrderStatus {

    /** 订单ID（复合主键之一） */
    @TableId
    private Integer orderid;

    /** 行号（复合主键之一） */
    private Integer linenum;

    /** 状态变更时间 */
    private LocalDate timestamp;

    /** 状态（P=待处理, C=完成, S=已发货, A=待支付） */
    private String status;
}
