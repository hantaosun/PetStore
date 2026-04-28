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

    /** 用户名 */
    @TableId
    private String username;

    /** 密码（明文存储，生产环境应加密） */
    private String password;
}
