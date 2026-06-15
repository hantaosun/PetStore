package com.petstore.vo;

import com.petstore.entity.LineItem;
import com.petstore.entity.Orders;
import com.petstore.entity.OrderStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 订单详情 VO
 */
@Data
public class OrderVO {

    private Integer orderid;
    private Integer accountId;
    private LocalDate orderdate;

    // 收货信息
    private String shipaddr1;
    private String shipaddr2;
    private String shipcity;
    private String shipstate;
    private String shipzip;
    private String shipcountry;
    private String shiptofirstname;
    private String shiptolastname;

    // 账单信息
    private String billaddr1;
    private String billaddr2;
    private String billcity;
    private String billstate;
    private String billzip;
    private String billcountry;
    private String billtofirstname;
    private String billtolastname;

    // 配送与支付
    private String courier;
    private BigDecimal totalprice;
    private String creditcard;
    private String exprdate;
    private String cardtype;
    private String locale;

    /** 订单状态（最新状态） */
    private String status;

    /** 订单明细列表 */
    private List<?> items;

    /** 订单状态历史 */
    private List<OrderStatus> statusHistory;

    /**
     * 从 Orders 实体构造（明细和状态需额外设置）
     */
    public static OrderVO from(Orders order) {
        OrderVO vo = new OrderVO();
        vo.setOrderid(order.getOrderid());
        vo.setAccountId(order.getAccountId());
        vo.setOrderdate(order.getOrderdate());
        vo.setShipaddr1(order.getShipaddr1());
        vo.setShipaddr2(order.getShipaddr2());
        vo.setShipcity(order.getShipcity());
        vo.setShipstate(order.getShipstate());
        vo.setShipzip(order.getShipzip());
        vo.setShipcountry(order.getShipcountry());
        vo.setShiptofirstname(order.getShiptofirstname());
        vo.setShiptolastname(order.getShiptolastname());
        vo.setBilladdr1(order.getBilladdr1());
        vo.setBilladdr2(order.getBilladdr2());
        vo.setBillcity(order.getBillcity());
        vo.setBillstate(order.getBillstate());
        vo.setBillzip(order.getBillzip());
        vo.setBillcountry(order.getBillcountry());
        vo.setBilltofirstname(order.getBilltofirstname());
        vo.setBilltolastname(order.getBilltolastname());
        vo.setCourier(order.getCourier());
        vo.setTotalprice(order.getTotalprice());
        // 脱敏处理：防止敏感信息泄露，只显示卡号后4位
        String card = order.getCreditcard();
        vo.setCreditcard(card != null && card.length() >= 4 ?
                "****" + card.substring(card.length() - 4) : "****");
        vo.setExprdate(order.getExprdate());
        vo.setCardtype(order.getCardtype());
        vo.setLocale(order.getLocale());
        return vo;
    }
}
