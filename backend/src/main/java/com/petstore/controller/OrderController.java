package com.petstore.controller;

import com.petstore.common.PageResult;
import com.petstore.common.Result;
import com.petstore.dto.OrderCreateDTO;
import com.petstore.security.UserContext;
import com.petstore.service.OrderService;
import com.petstore.vo.OrderVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 订单控制器
 * 所有接口均需要 JWT 认证
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 创建订单（从购物车结算）
     * POST /api/orders
     */
    @PostMapping
    public Result<OrderVO> createOrder(@Valid @RequestBody OrderCreateDTO dto) {
        Integer accountId = UserContext.get();
        OrderVO vo = orderService.createOrder(accountId, dto);
        return Result.success("订单创建成功", vo);
    }

    /**
     * 分页查询当前用户订单列表
     * GET /api/orders?page=0&size=10
     */
    @GetMapping
    public Result<PageResult<OrderVO>> getOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Integer accountId = UserContext.get();
        return Result.success(orderService.getOrders(accountId, page, size));
    }

    /**
     * 获取订单详情（含商品明细和状态历史）
     * GET /api/orders/{orderid}
     */
    @GetMapping("/{orderid}")
    public Result<OrderVO> getOrderById(@PathVariable int orderid) {
        Integer accountId = UserContext.get();
        return Result.success(orderService.getOrderById(accountId, orderid));
    }

    /**
     * 取消订单（用户取消自己的P状态订单）
     * PUT /api/orders/{orderid}/cancel
     */
    @PutMapping("/{orderid}/cancel")
    public Result<Void> cancelOrder(@PathVariable int orderid) {
        Integer accountId = UserContext.get();
        orderService.cancelOrder(accountId, orderid);
        return Result.success("订单已取消", null);
    }

    /**
     * 更新订单状态（管理员功能）
     * PUT /api/orders/{orderid}/status
     *
     * @param status 新状态（P=待处理, S=已发货, C=已完成）
     */
    @PutMapping("/{orderid}/status")
    public Result<OrderVO> updateOrderStatus(
            @PathVariable int orderid,
            @RequestParam String status) {
        return Result.success(orderService.updateOrderStatus(orderid, status));
    }
}
