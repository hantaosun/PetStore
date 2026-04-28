package com.petstore.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 宠物分类实体
 * 对应数据库表：category
 * 分类：FISH, DOGS, CATS, BIRDS, REPTILES
 */
@Data
@TableName("category")
public class Category {

    /** 分类ID（FISH/DOGS/CATS/BIRDS/REPTILES） */
    @TableId
    private String catid;

    /** 分类名称（英文） */
    private String name;

    /** 分类描述（包含图片HTML标签） */
    private String descn;
}
