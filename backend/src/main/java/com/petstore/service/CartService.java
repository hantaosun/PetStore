package com.petstore.service;

import com.petstore.dto.CartItemDTO;
import com.petstore.vo.CartVO;

/**
 * 购物车服务接口
 * 购物车存储在服务器内存中（ConcurrentHashMap），Key 为用户ID
 * 注意：服务重启后购物车数据会丢失，生产环境应使用 Redis 持久化
 */
public interface CartService {

    /**
     * 获取当前用户购物车
     *
     * @param userId 用户ID
     */
    CartVO getCart(String userId);

    /**
     * 添加商品到购物车（若已存在则累加数量）
     *
     * @param userId 用户ID
     * @param dto    添加请求（itemid + quantity）
     */
    CartVO addItem(String userId, CartItemDTO dto);

    /**
     * 更新购物车商品数量
     *
     * @param userId 用户ID
     * @param dto    更新请求（itemid + quantity）
     */
    CartVO updateItem(String userId, CartItemDTO dto);

    /**
     * 从购物车删除商品
     *
     * @param userId 用户ID
     * @param itemid 规格ID
     */
    CartVO removeItem(String userId, String itemid);

    /**
     * 清空购物车
     *
     * @param userId 用户ID
     */
    void clearCart(String userId);
}
