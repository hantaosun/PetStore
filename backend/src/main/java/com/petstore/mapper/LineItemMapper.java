package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petstore.entity.LineItem;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 订单明细 Mapper
 */
@Mapper
public interface LineItemMapper extends BaseMapper<LineItem> {

    /**
     * 查询订单下所有商品明细
     */
    @Select("SELECT * FROM lineitem WHERE orderid = #{orderid} ORDER BY linenum")
    List<LineItem> findByOrderid(@Param("orderid") int orderid);

    /**
     * 插入订单明细（手动处理复合主键）
     */
    @Insert("INSERT INTO lineitem (orderid, linenum, itemid, quantity, unitprice) " +
            "VALUES (#{orderid}, #{linenum}, #{itemid}, #{quantity}, #{unitprice})")
    int insertLineItem(LineItem lineItem);
}
