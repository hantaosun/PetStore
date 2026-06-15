package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petstore.entity.OrderStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单状态 Mapper
 *
 * 注意：orderstatus 表为复合主键 (orderid, linenum)，OrderStatus 实体未标注 @TableId。
 * 禁止调用 BaseMapper 的 selectById/updateById/deleteById 等单主键方法。
 * 所有数据库操作必须使用自定义方法。
 */
@Mapper
public interface OrderStatusMapper extends BaseMapper<OrderStatus> {

    /**
     * 查询订单状态历史
     */
    List<OrderStatus> findByOrderid(@Param("orderid") int orderid);

    /**
     * 查询订单最新状态
     */
    OrderStatus findLatestByOrderid(@Param("orderid") int orderid);

    /**
     * 插入订单状态记录
     */
    int insertStatus(OrderStatus orderStatus);

    /**
     * 更新订单状态
     */
    int updateStatus(OrderStatus orderStatus);
}
