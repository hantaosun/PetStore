package com.petstore.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

/**
 * 订单状态实体
 * 对应数据库表：orderstatus
 * 复合主键：(orderid, linenum)
 * 由于 MyBatis-Plus 原生不支持复合主键，所有数据库操作均通过自定义 SQL 方法完成，
 * 不应调用 BaseMapper 的 selectById/updateById/deleteById 等单主键方法。
 * 保留 @TableId 仅用于框架启动时识别主键字段，避免警告。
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
