package com.petstore.dto;

import jakarta.validation.constraints.Email;
import lombok.Data;

/**
 * 更新账户信息请求 DTO
 */
@Data
public class UpdateAccountDTO {

    @Email(message = "邮箱格式不正确")
    private String email;

    private String nickname;

    private String firstname;
    private String lastname;
    private String phone;
    private String addr1;
    private String addr2;
    private String city;
    private String state;
    private String zip;
    private String country;
}
