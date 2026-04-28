package com.petstore.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 用户账户实体
 * 对应数据库表：account
 */
@Data
@TableName("account")
public class Account {

    /** 用户ID（登录名） */
    @TableId
    private String userid;

    /** 电子邮箱 */
    private String email;

    /** 名字 */
    private String firstname;

    /** 姓氏 */
    private String lastname;

    /** 状态 (OK=正常) */
    private String status;

    /** 主要地址 */
    private String addr1;

    /** 地址补充 */
    private String addr2;

    /** 城市 */
    private String city;

    /** 省/州 */
    private String state;

    /** 邮政编码 */
    private String zip;

    /** 国家 */
    private String country;

    /** 手机号 */
    private String phone;
}
