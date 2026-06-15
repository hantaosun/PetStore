package com.petstore.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 序列号生成器实体
 * 对应数据库表：sequence
 * 用于生成订单ID等自增序列
 * 目前只用于order
 */
@Data
@TableName("sequence")
public class Sequence {

    /** 序列名称（ordernum/linenum） */
    @TableId
    private String name;

    /** 下一个可用ID */
    private Integer nextid;
}
