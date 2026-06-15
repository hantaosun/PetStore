package com.petstore.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 登录凭证实体
 * 对应数据库表：signon
 */
@Data
@TableName("signon")
public class Signon {

    /** 关联 account.id */
    @TableId
    private Integer accountId;

    /** 密码（BCrypt加密） */
    private String password;
}
