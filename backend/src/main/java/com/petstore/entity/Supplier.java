package com.petstore.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 供应商实体
 * 对应数据库表：supplier
 */
@Data
@TableName("supplier")
public class Supplier {

    /** 供应商ID */
    @TableId
    private Integer suppid;

    /** 供应商名称 */
    private String name;

    /** 状态（AC=活跃） */
    private String status;

    /** 地址1 */
    private String addr1;

    /** 地址2 */
    private String addr2;

    /** 城市 */
    private String city;

    /** 省/州 */
    private String state;

    /** 邮编 */
    private String zip;

    /** 电话 */
    private String phone;
}
