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
        String userId = UserContext.get();
        OrderVO vo = orderService.createOrder(userId, dto);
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
        String userId = UserContext.get();
        return Result.success(orderService.getOrders(userId, page, size));
    }

    /**
     * 获取订单详情（含商品明细和状态历史）
     * GET /api/orders/{orderid}
     */
    @GetMapping("/{orderid}")
    public Result<OrderVO> getOrderById(@PathVariable int orderid) {
        String userId = UserContext.get();
        return Result.success(orderService.getOrderById(userId, orderid));
    }
}
