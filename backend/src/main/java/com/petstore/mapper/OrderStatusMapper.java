package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petstore.entity.OrderStatus;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 订单状态 Mapper
 */
@Mapper
public interface OrderStatusMapper extends BaseMapper<OrderStatus> {

    /**
     * 查询订单状态历史
     */
    @Select("SELECT * FROM orderstatus WHERE orderid = #{orderid} ORDER BY linenum")
    List<OrderStatus> findByOrderid(@Param("orderid") int orderid);

    /**
     * 插入订单状态记录
     */
    @Insert("INSERT INTO orderstatus (orderid, linenum, timestamp, status) " +
            "VALUES (#{orderid}, #{linenum}, #{timestamp}, #{status})")
    int insertStatus(OrderStatus orderStatus);
}
