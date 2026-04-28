package com.petstore.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 分类横幅图片实体
 * 对应数据库表：bannerdata
 */
@Data
@TableName("bannerdata")
public class Bannerdata {

    /** 分类ID（与 category 对应） */
    @TableId
    private String favcategory;

    /** 横幅图片 HTML 标签 */
    private String bannername;
}
