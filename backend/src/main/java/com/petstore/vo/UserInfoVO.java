package com.petstore.vo;

import com.petstore.entity.Account;
import lombok.Data;

/**
 * 用户信息 VO（返回给前端的用户数据，不含密码）
 */
@Data
public class UserInfoVO {

    private Integer id;
    private String username;
    private String email;
    private String firstname;
    private String lastname;
    private String status;
    private String addr1;
    private String addr2;
    private String city;
    private String state;
    private String zip;
    private String country;
    private String phone;
    private String nickname;
    private String avatarUrl;

    /**
     * 从 Account 实体构造
     */
    public static UserInfoVO from(Account account) {
        if (account == null) return null;
        UserInfoVO vo = new UserInfoVO();
        vo.setId(account.getId());
        vo.setUsername(account.getUsername());
        vo.setEmail(account.getEmail());
        vo.setFirstname(account.getFirstname());
        vo.setLastname(account.getLastname());
        vo.setStatus(account.getStatus());
        vo.setAddr1(account.getAddr1());
        vo.setAddr2(account.getAddr2());
        vo.setCity(account.getCity());
        vo.setState(account.getState());
        vo.setZip(account.getZip());
        vo.setCountry(account.getCountry());
        vo.setPhone(account.getPhone());
        vo.setNickname(account.getNickname());
        vo.setAvatarUrl(account.getAvatarUrl());
        return vo;
    }
}
