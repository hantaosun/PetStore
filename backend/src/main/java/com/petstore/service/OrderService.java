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
     * 流程：获取购物车 → 生成订单ID → 插入orders → 插入lineitem → 插入orderstatus → 扣减库存 → 清空购物车
     *
     * @param userId 当前用户ID
     * @param dto    订单创建请求
     * @return 新建订单的摘要信息
     */
    OrderVO createOrder(String userId, OrderCreateDTO dto);

    /**
     * 分页查询当前用户的订单列表
     *
     * @param userId 用户ID
     * @param page   页码（0-based）
     * @param size   每页大小
     */
    PageResult<OrderVO> getOrders(String userId, int page, int size);

    /**
     * 获取订单详情（含明细和状态历史）
     *
     * @param userId  用户ID（用于权限校验）
     * @param orderid 订单ID
     */
    OrderVO getOrderById(String userId, int orderid);
}
