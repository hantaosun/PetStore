package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petstore.entity.Sequence;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 序列号 Mapper
 * 用于生成订单ID等自增序列
 */
@Mapper
public interface SequenceMapper extends BaseMapper<Sequence> {

    /**
     * 获取下一个序列值（先获取再更新，需配合事务和同步使用）
     */
    @Select("SELECT nextid FROM sequence WHERE name = #{name} FOR UPDATE")
    Integer getNextId(@Param("name") String name);

    /**
     * 递增序列值
     */
    @Update("UPDATE sequence SET nextid = nextid + 1 WHERE name = #{name}")
    int increment(@Param("name") String name);
}
