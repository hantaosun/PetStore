package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petstore.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 订单 Mapper
 */
@Mapper
public interface OrdersMapper extends BaseMapper<Orders> {

    /**
     * 分页查询用户订单（按下单时间倒序）
     */
    @Select("SELECT * FROM orders WHERE userid = #{userid} ORDER BY orderdate DESC, orderid DESC")
    IPage<Orders> findByUserid(IPage<Orders> page, @Param("userid") String userid);
}
