package com.petstore.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("address")
public class Address {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer accountId;

    private String contactName;

    private String phone;

    private String addr1;

    private String addr2;

    private String city;

    private String state;

    private String zip;

    private String country;

    private Integer isDefault;

    private LocalDateTime createdAt;
}
