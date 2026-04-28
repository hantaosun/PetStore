package com.petstore.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petstore.common.PageResult;
import com.petstore.common.exception.BusinessException;
import com.petstore.dto.OrderCreateDTO;
import com.petstore.entity.*;
import com.petstore.mapper.*;
import com.petstore.service.CartService;
import com.petstore.service.OrderService;
import com.petstore.vo.CartItemVO;
import com.petstore.vo.CartVO;
import com.petstore.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 订单服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrdersMapper ordersMapper;
    private final LineItemMapper lineItemMapper;
    private final OrderStatusMapper orderStatusMapper;
    private final InventoryMapper inventoryMapper;
    private final SequenceMapper sequenceMapper;
    private final CartService cartService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO createOrder(String userId, OrderCreateDTO dto) {
        // 1. 检查购物车不为空
        CartVO cart = cartService.getCart(userId);
        if (cart.getItems().isEmpty()) {
            throw new BusinessException("购物车为空，无法下单");
        }

        // 2. 生成唯一订单ID（通过 sequence 表）
        int orderId = generateOrderId();

        // 3. 计算订单总价
        BigDecimal totalPrice = cart.getTotalPrice();

        // 4. 创建订单记录
        Orders order = new Orders();
        order.setOrderid(orderId);
        order.setUserid(userId);
        order.setOrderdate(LocalDate.now());
        // 收货信息
        order.setShiptofirstname(dto.getShiptofirstname());
        order.setShiptolastname(dto.getShiptolastname() != null ? dto.getShiptolastname() : "");
        order.setShipaddr1(dto.getShipaddr1());
        order.setShipaddr2(dto.getShipaddr2() != null ? dto.getShipaddr2() : "");
        order.setShipcity(dto.getShipcity());
        order.setShipstate(dto.getShipstate() != null ? dto.getShipstate() : "");
        order.setShipzip(dto.getShipzip() != null ? dto.getShipzip() : "");
        order.setShipcountry(dto.getShipcountry() != null ? dto.getShipcountry() : "China");
        // 账单信息
        order.setBilltofirstname(dto.getBilltofirstname() != null ? dto.getBilltofirstname() : dto.getShiptofirstname());
        order.setBilltolastname(dto.getBilltolastname() != null ? dto.getBilltolastname() : "");
        order.setBilladdr1(dto.getBilladdr1() != null ? dto.getBilladdr1() : dto.getShipaddr1());
        order.setBilladdr2(dto.getBilladdr2() != null ? dto.getBilladdr2() : "");
        order.setBillcity(dto.getBillcity() != null ? dto.getBillcity() : dto.getShipcity());
        order.setBillstate(dto.getBillstate() != null ? dto.getBillstate() : "");
        order.setBillzip(dto.getBillzip() != null ? dto.getBillzip() : "");
        order.setBillcountry(dto.getBillcountry() != null ? dto.getBillcountry() : "China");
        // 配送和支付
        order.setCourier(dto.getCourier());
        order.setTotalprice(totalPrice);
        order.setCreditcard(dto.getCreditcard());
        order.setExprdate(dto.getExprdate());
        order.setCardtype(dto.getCardtype());
        order.setLocale(dto.getLocale() != null ? dto.getLocale() : "zh_CN");
        ordersMapper.insert(order);

        // 5. 插入订单明细 + 扣减库存
        List<CartItemVO> cartItems = cart.getItems();
        for (int i = 0; i < cartItems.size(); i++) {
            CartItemVO cartItem = cartItems.get(i);
            int linenum = i + 1;

            // 插入订单明细
            LineItem lineItem = new LineItem();
            lineItem.setOrderid(orderId);
            lineItem.setLinenum(linenum);
            lineItem.setItemid(cartItem.getItemid());
            lineItem.setQuantity(cartItem.getQuantity());
            lineItem.setUnitprice(cartItem.getListprice());
            lineItemMapper.insertLineItem(lineItem);

            // 扣减库存（若库存不足则抛异常，事务回滚）
            int updated = inventoryMapper.decreaseInventory(cartItem.getItemid(), cartItem.getQuantity());
            if (updated == 0) {
                throw new BusinessException("商品 " + cartItem.getName() + " 库存不足，请调整购买数量");
            }
        }

        // 6. 插入初始订单状态
        OrderStatus orderStatus = new OrderStatus();
        orderStatus.setOrderid(orderId);
        orderStatus.setLinenum(1);
        orderStatus.setTimestamp(LocalDate.now());
        orderStatus.setStatus("P"); // P=待处理
        orderStatusMapper.insertStatus(orderStatus);

        // 7. 清空购物车
        cartService.clearCart(userId);

        log.info("用户 [{}] 创建订单成功，订单ID: {}, 总价: {}", userId, orderId, totalPrice);

        // 8. 构建返回值
        OrderVO vo = OrderVO.from(order);
        vo.setStatus("P");
        vo.setItems(lineItemMapper.findByOrderid(orderId));
        return vo;
    }

    @Override
    public PageResult<OrderVO> getOrders(String userId, int page, int size) {
        Page<Orders> pageParam = new Page<>(page + 1L, size);
        IPage<Orders> result = ordersMapper.findByUserid(pageParam, userId);
        List<OrderVO> voList = result.getRecords().stream()
                .map(order -> {
                    OrderVO vo = OrderVO.from(order);
                    // 获取订单最新状态
                    List<OrderStatus> statusList = orderStatusMapper.findByOrderid(order.getOrderid());
                    if (!statusList.isEmpty()) {
                        vo.setStatus(statusList.get(statusList.size() - 1).getStatus());
                    } else {
                        vo.setStatus("P");
                    }
                    // 列表页不需要加载明细，性能优先
                    return vo;
                })
                .collect(Collectors.toList());
        return new PageResult<>(voList, result.getTotal(), page, size);
    }

    @Override
    public OrderVO getOrderById(String userId, int orderid) {
        Orders order = ordersMapper.selectById(orderid);
        if (order == null) {
            throw BusinessException.notFound("订单 " + orderid);
        }
        // 权限校验：只能查看自己的订单
        if (!order.getUserid().equals(userId)) {
            throw BusinessException.forbidden();
        }

        OrderVO vo = OrderVO.from(order);
        // 加载订单明细
        vo.setItems(lineItemMapper.findByOrderid(orderid));
        // 加载状态历史
        List<OrderStatus> statusHistory = orderStatusMapper.findByOrderid(orderid);
        vo.setStatusHistory(statusHistory);
        if (!statusHistory.isEmpty()) {
            vo.setStatus(statusHistory.get(statusHistory.size() - 1).getStatus());
        } else {
            vo.setStatus("P");
        }
        return vo;
    }

    /**
     * 通过 sequence 表生成唯一订单ID（加锁保证并发安全）
     */
    private synchronized int generateOrderId() {
        Integer nextId = sequenceMapper.getNextId("ordernum");
        if (nextId == null) {
            throw new BusinessException("无法生成订单ID，请联系管理员");
        }
        sequenceMapper.increment("ordernum");
        return nextId;
    }
}
