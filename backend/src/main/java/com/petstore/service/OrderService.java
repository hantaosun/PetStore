package com.petstore.service;

import com.petstore.common.PageResult;
import com.petstore.dto.OrderCreateDTO;
import com.petstore.vo.OrderVO;

/**
 * 订单服务接口
 */
public interface OrderService {

    /**
     * 创建订单
     */
    OrderVO createOrder(Integer accountId, OrderCreateDTO dto);

    /**
     * 分页查询当前用户的订单列表
     */
    PageResult<OrderVO> getOrders(Integer accountId, int page, int size);

    /**
     * 获取订单详情（含明细和状态历史）
     */
    OrderVO getOrderById(Integer accountId, int orderid);

    /**
     * 更新订单状态（管理员功能）
     */
    OrderVO updateOrderStatus(int orderid, String status);

    /**
     * 取消订单（用户取消自己的P状态订单，恢复库存）
     */
    void cancelOrder(Integer accountId, int orderid);
}
