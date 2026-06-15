package com.petstore.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 订单实体
 * 对应数据库表：orders
 * 注：orders 在 MySQL 中非保留字，可以直接使用
 */
@Data
@TableName("orders")
public class Orders {

    /** 订单ID */
    @TableId
    private Integer orderid;

    /** 下单用户ID（外键 → account.id） */
    private Integer accountId;

    /** 下单日期 */
    private LocalDate orderdate;

    // ===== 收货信息 =====

    /** 收货地址1 */
    private String shipaddr1;

    /** 收货地址2 */
    private String shipaddr2;

    /** 收货城市 */
    private String shipcity;

    /** 收货省/州 */
    private String shipstate;

    /** 收货邮编 */
    private String shipzip;

    /** 收货国家 */
    private String shipcountry;

    /** 收货人名字 */
    private String shiptofirstname;

    /** 收货人姓氏 */
    private String shiptolastname;

    // ===== 账单信息 =====

    /** 账单地址1 */
    private String billaddr1;

    /** 账单地址2 */
    private String billaddr2;

    /** 账单城市 */
    private String billcity;

    /** 账单省/州 */
    private String billstate;

    /** 账单邮编 */
    private String billzip;

    /** 账单国家 */
    private String billcountry;

    /** 账单人名字 */
    private String billtofirstname;

    /** 账单人姓氏 */
    private String billtolastname;

    // ===== 配送与支付 =====

    /** 配送方式（SF/YTO/JD等） */
    private String courier;

    /** 订单总金额 */
    private BigDecimal totalprice;

    /** 信用卡号 */
    private String creditcard;

    /** 信用卡有效期 */
    private String exprdate;

    /** 支付卡类型（Visa/MasterCard/Alipay/WeChat） */
    private String cardtype;

    /** 地区/语言 */
    private String locale;
}
