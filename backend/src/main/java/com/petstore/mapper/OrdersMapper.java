package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petstore.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;

/**
 * 订单 Mapper
 */
@Mapper
public interface OrdersMapper extends BaseMapper<Orders> {

    /**
     * 分页查询用户订单（按下单时间倒序）
     */
    IPage<Orders> findByAccountId(IPage<Orders> page, @Param("accountId") Integer accountId);

    /**
     * 按状态查询订单
     */
    IPage<Orders> findByStatus(IPage<Orders> page, @Param("status") String status);

    /**
     * 按日期范围查询订单
     */
    IPage<Orders> findByDateRange(IPage<Orders> page,
                                  @Param("startDate") LocalDate startDate,
                                  @Param("endDate") LocalDate endDate);
}
