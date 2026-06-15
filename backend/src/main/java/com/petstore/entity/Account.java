package com.petstore.entity;

import com.baomidou.mybatisplus.annotation.IdType;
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

    /** 自增用户ID */
    @TableId(type = IdType.AUTO)
    private Integer id;

    //用户名（登录名）
    private String username;

    //电子邮箱
    private String email;

    //名字
    private String firstname;

    //姓氏
    private String lastname;

    //状态
    private String status;

    //主要地址
    private String addr1;

    //地址补充
    private String addr2;

    //城市
    private String city;

    //省/州
    private String state;

    //邮政编码
    private String zip;

    //国家
    private String country;

    //手机号
    private String phone;

    //头像URL
    private String avatarUrl;

    //邮箱是否已验证
    private Integer emailVerified;

    //用户昵称（可重复，用于展示）
    private String nickname;
}
