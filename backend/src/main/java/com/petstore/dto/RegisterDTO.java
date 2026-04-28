package com.petstore.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户注册请求 DTO
 */
@Data
public class RegisterDTO {

    // ===== 登录信息 =====

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 25, message = "用户名长度为 3~25 位")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 25, message = "密码长度为 6~25 位")
    private String password;

    // ===== 账户信息 =====

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;

    @NotBlank(message = "名字不能为空")
    private String firstname;

    private String lastname;

    @NotBlank(message = "手机号不能为空")
    private String phone;

    @NotBlank(message = "地址不能为空")
    private String addr1;

    private String addr2;

    @NotBlank(message = "城市不能为空")
    private String city;

    private String state;

    private String zip;

    private String country;

    // ===== 偏好信息 =====

    private String langpref;

    private String favcategory;

    private Integer mylistopt;

    private Integer banneropt;
}
