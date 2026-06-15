package com.petstore.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 用户偏好设置实体
 * 对应数据库表：profile
 */
@Data
@TableName("profile")
public class Profile {

    /** 关联 account.id */
    @TableId
    private Integer accountId;

    /** 语言偏好（english/chinese/japanese） */
    private String langpref;

    /** 最喜欢的宠物分类 */
    private String favcategory;

    /** 是否开启个性化列表（1=是, 0=否） */
    private Integer mylistopt;

    /** 是否显示横幅（1=是, 0=否） */
    private Integer banneropt;
}
