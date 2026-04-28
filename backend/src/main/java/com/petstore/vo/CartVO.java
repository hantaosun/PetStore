package com.petstore.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 购物车响应 VO
 */
@Data
public class CartVO {

    /** 购物车商品列表 */
    private List<CartItemVO> items;

    /** 商品总件数 */
    private int totalItems;

    /** 订单总价 */
    private BigDecimal totalPrice;

    public CartVO(List<CartItemVO> items) {
        this.items = items;
        this.totalItems = items.stream().mapToInt(CartItemVO::getQuantity).sum();
        this.totalPrice = items.stream()
                .map(i -> i.getListprice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
