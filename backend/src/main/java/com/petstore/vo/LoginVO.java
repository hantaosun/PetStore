package com.petstore.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录成功响应 VO
 */
@Data
@AllArgsConstructor
public class LoginVO {

    /** JWT Token */
    private String token;

    /** 用户基础信息 */
    private UserInfoVO user;
}
