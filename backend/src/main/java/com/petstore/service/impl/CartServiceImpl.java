package com.petstore.service.impl;

import com.petstore.common.exception.BusinessException;
import com.petstore.dto.CartItemDTO;
import com.petstore.entity.Item;
import com.petstore.entity.Product;
import com.petstore.mapper.ItemMapper;
import com.petstore.mapper.ProductMapper;
import com.petstore.service.CartService;
import com.petstore.vo.CartItemVO;
import com.petstore.vo.CartVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 购物车服务实现（基于内存存储）
 * 注意：服务重启后购物车数据丢失，生产环境应迁移至 Redis
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final ItemMapper itemMapper;
    private final ProductMapper productMapper;

    /** 内存购物车：Key=userId, Value=购物车商品列表 */
    private final ConcurrentHashMap<String, List<CartItemVO>> cartStore = new ConcurrentHashMap<>();

    @Override
    public CartVO getCart(String userId) {
        return new CartVO(getUserCart(userId));
    }

    @Override
    public CartVO addItem(String userId, CartItemDTO dto) {
        List<CartItemVO> cart = getUserCart(userId);

        // 检查商品是否已在购物车中
        CartItemVO existing = findInCart(cart, dto.getItemid());
        if (existing != null) {
            // 已存在则累加数量
            existing.setQuantity(existing.getQuantity() + dto.getQuantity());
        } else {
            // 查询商品和规格信息
            Item item = itemMapper.selectById(dto.getItemid());
            if (item == null) {
                throw BusinessException.notFound("规格 " + dto.getItemid());
            }
            if (!"P".equals(item.getStatus())) {
                throw new BusinessException("该规格商品暂时无法购买");
            }
            Product product = productMapper.selectById(item.getProductid());

            CartItemVO cartItem = new CartItemVO();
            cartItem.setItemid(item.getItemid());
            cartItem.setProductid(item.getProductid());
            cartItem.setProductName(product != null ? product.getName() : item.getProductid());
            cartItem.setAttr1(item.getAttr1());
            cartItem.setName(cartItem.getProductName() +
                    (item.getAttr1() != null ? " - " + item.getAttr1() : ""));
            cartItem.setListprice(item.getListprice());
            cartItem.setQuantity(dto.getQuantity());
            cart.add(cartItem);
        }

        log.debug("用户 [{}] 添加商品到购物车: {}", userId, dto.getItemid());
        return new CartVO(cart);
    }

    @Override
    public CartVO updateItem(String userId, CartItemDTO dto) {
        List<CartItemVO> cart = getUserCart(userId);
        CartItemVO item = findInCart(cart, dto.getItemid());
        if (item == null) {
            throw BusinessException.notFound("购物车中的商品 " + dto.getItemid());
        }
        if (dto.getQuantity() <= 0) {
            // 数量为0则删除
            cart.remove(item);
        } else {
            item.setQuantity(dto.getQuantity());
        }
        return new CartVO(cart);
    }

    @Override
    public CartVO removeItem(String userId, String itemid) {
        List<CartItemVO> cart = getUserCart(userId);
        cart.removeIf(item -> item.getItemid().equals(itemid));
        return new CartVO(cart);
    }

    @Override
    public void clearCart(String userId) {
        cartStore.remove(userId);
    }

    // ===== 私有辅助方法 =====

    /**
     * 获取用户购物车（不存在则创建空列表）
     */
    private List<CartItemVO> getUserCart(String userId) {
        return cartStore.computeIfAbsent(userId, k -> new ArrayList<>());
    }

    /**
     * 在购物车中查找指定规格商品
     */
    private CartItemVO findInCart(List<CartItemVO> cart, String itemid) {
        return cart.stream()
                .filter(item -> item.getItemid().equals(itemid))
                .findFirst()
                .orElse(null);
    }
}
