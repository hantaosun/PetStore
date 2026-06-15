package com.petstore.service;

import com.petstore.dto.CartItemDTO;
import com.petstore.vo.CartVO;

/**
 * 购物车服务接口
 */
public interface CartService {

    /**
     * 获取当前用户购物车
     */
    CartVO getCart(Integer accountId);

    /**
     * 添加商品到购物车（若已存在则累加数量）
     */
    CartVO addItem(Integer accountId, CartItemDTO dto);

    /**
     * 更新购物车商品数量
     */
    CartVO updateItem(Integer accountId, CartItemDTO dto);

    /**
     * 从购物车删除商品
     */
    CartVO removeItem(Integer accountId, String itemid);

    /**
     * 清空购物车
     */
    void clearCart(Integer accountId);
}
