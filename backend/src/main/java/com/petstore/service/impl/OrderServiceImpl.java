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
import com.petstore.vo.OrderItemVO;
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
    private final CouponMapper couponMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO createOrder(Integer accountId, OrderCreateDTO dto) {
        // 1. 检查购物车不为空
        CartVO cart = cartService.getCart(accountId);
        if (cart.getItems().isEmpty()) {
            throw new BusinessException("购物车为空，无法下单");
        }

        // 2. 生成唯一订单ID（通过 sequence 表）
        int orderId = generateOrderId();

        // 3. 计算订单总价
        BigDecimal totalPrice = cart.getTotalPrice();
        String appliedCoupon = null;

        // 3.5. 优惠券处理
        if (dto.getCouponCode() != null && !dto.getCouponCode().isBlank()) {
            Coupon coupon = couponMapper.findByCode(dto.getCouponCode().toUpperCase());
            if (coupon == null || coupon.getUsedCount() >= coupon.getUsageLimit()
                    || (coupon.getExpiryDate() != null && coupon.getExpiryDate().isBefore(LocalDate.now()))) {
                throw new BusinessException(400, "优惠码无效或已过期");
            }
            if (totalPrice.compareTo(coupon.getMinAmount()) < 0) {
                throw new BusinessException(400, "订单金额需满 ¥" + coupon.getMinAmount() + " 才能使用");
            }
            // 优惠券折扣类型：PERCENT=百分比折扣（如10% off），FIXED=固定金额折扣（如减¥20）
            BigDecimal discount;
            if ("PERCENT".equals(coupon.getDiscountType())) {
                discount = totalPrice.multiply(coupon.getDiscountValue()).divide(new BigDecimal("100"));
            } else {
                discount = coupon.getDiscountValue();
            }
            totalPrice = totalPrice.subtract(discount);
            // 折后价不能为负
            if (totalPrice.compareTo(BigDecimal.ZERO) < 0) totalPrice = BigDecimal.ZERO;
            appliedCoupon = coupon.getCode();
            log.info("优惠券 [{}] 应用成功，折扣 ¥{}，折后 ¥{}", appliedCoupon, discount, totalPrice);
        }

        // 4. 创建订单记录
        Orders order = new Orders();
        order.setOrderid(orderId);
        order.setAccountId(accountId);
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

        // 7. 扣减优惠券使用次数
        if (appliedCoupon != null) {
            Coupon coupon = couponMapper.findByCode(appliedCoupon);
            if (coupon != null) {
                coupon.setUsedCount(coupon.getUsedCount() + 1);
                couponMapper.updateById(coupon);
            }
        }

        // 8. 清空购物车
        cartService.clearCart(accountId);

        log.info("用户 [{}] 创建订单成功，订单ID: {}, 总价: {}", accountId, orderId, totalPrice);

        // 8. 构建返回值
        OrderVO vo = OrderVO.from(order);
        vo.setStatus("P");
        vo.setItems(lineItemMapper.findByOrderid(orderId));
        return vo;
    }

    @Override
    public PageResult<OrderVO> getOrders(Integer accountId, int page, int size) {
        Page<Orders> pageParam = new Page<>(page + 1L, size);
        IPage<Orders> result = ordersMapper.findByAccountId(pageParam, accountId);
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
                    return vo;
                })
                .collect(Collectors.toList());
        return new PageResult<>(voList, result.getTotal(), page, size);
    }

    @Override
    public OrderVO getOrderById(Integer accountId, int orderid) {
        Orders order = ordersMapper.selectById(orderid);
        if (order == null) {
            throw BusinessException.notFound("订单 " + orderid);
        }
        // 权限校验：只能查看自己的订单
        if (!order.getAccountId().equals(accountId)) {
            throw BusinessException.forbidden();
        }

        OrderVO vo = OrderVO.from(order);
        // 加载订单明细（含商品名称）
        List<OrderItemVO> items = lineItemMapper.findOrderItemsByOrderid(orderid);
        // 从商品描述 HTML 中提取图片 URL。
        // 商品图片路径嵌在 <img src="..."> 标签中（历史数据格式），故用正则解析。
        for (OrderItemVO item : items) {
            if (item.getDescn() != null) {
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("src=\"([^\"]+)\"").matcher(item.getDescn());
                if (m.find()) {
                    String filename = m.group(1).replaceAll(".*/", "");
                    item.setImage("/images/" + filename);
                }
            }
            item.setDescn(null);
        }
        vo.setItems(items);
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO updateOrderStatus(int orderid, String status) {
        Orders order = ordersMapper.selectById(orderid);
        if (order == null) {
            throw BusinessException.notFound("订单 " + orderid);
        }
        // 获取当前最大行号
        List<OrderStatus> history = orderStatusMapper.findByOrderid(orderid);
        int nextLinenum = history.size() + 1;

        OrderStatus orderStatus = new OrderStatus();
        orderStatus.setOrderid(orderid);
        orderStatus.setLinenum(nextLinenum);
        orderStatus.setTimestamp(LocalDate.now());
        orderStatus.setStatus(status);
        orderStatusMapper.insertStatus(orderStatus);

        log.info("订单 {} 状态已更新为: {}", orderid, status);

        OrderVO vo = OrderVO.from(order);
        vo.setItems(lineItemMapper.findByOrderid(orderid));
        vo.setStatusHistory(orderStatusMapper.findByOrderid(orderid));
        vo.setStatus(status);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Integer accountId, int orderid) {
        Orders order = ordersMapper.selectById(orderid);
        if (order == null) {
            throw BusinessException.notFound("订单 " + orderid);
        }
        if (!order.getAccountId().equals(accountId)) {
            throw BusinessException.forbidden();
        }

        // 获取订单最新状态
        List<OrderStatus> statusHistory = orderStatusMapper.findByOrderid(orderid);
        String currentStatus = statusHistory.isEmpty() ? "P" : statusHistory.get(statusHistory.size() - 1).getStatus();
        if (!"P".equals(currentStatus)) {
            throw new BusinessException("只有待处理状态的订单才能取消");
        }

        // 恢复库存
        List<LineItem> lineItems = lineItemMapper.findByOrderid(orderid);
        for (LineItem item : lineItems) {
            inventoryMapper.increaseInventory(item.getItemid(), item.getQuantity());
        }

        // 更新状态为取消
        int nextLinenum = statusHistory.size() + 1;
        OrderStatus cancelled = new OrderStatus();
        cancelled.setOrderid(orderid);
        cancelled.setLinenum(nextLinenum);
        cancelled.setTimestamp(LocalDate.now());
        cancelled.setStatus("X"); // X = 已取消
        orderStatusMapper.insertStatus(cancelled);

        log.info("用户 [{}] 取消订单 [{}]，库存已恢复", accountId, orderid);
    }

    /**
     * 通过 sequence 表生成唯一订单ID。
     * 采用"先取后增"策略：取当前值作为本次ID，再递增供下次使用。
     * 使用 synchronized 保证 JVM 级别并发安全（适用于单机部署），
     * 集群环境需改用数据库行锁（SELECT ... FOR UPDATE）或分布式ID方案（如雪花算法）。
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
