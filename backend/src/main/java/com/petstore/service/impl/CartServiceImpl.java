package com.petstore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.petstore.common.exception.BusinessException;
import com.petstore.dto.CartItemDTO;
import com.petstore.entity.CartItem;
import com.petstore.entity.Item;
import com.petstore.entity.Product;
import com.petstore.mapper.CartItemMapper;
import com.petstore.mapper.ItemMapper;
import com.petstore.mapper.ProductMapper;
import com.petstore.service.CartService;
import com.petstore.vo.CartItemVO;
import com.petstore.vo.CartVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 购物车服务实现（基于数据库持久化）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartItemMapper cartItemMapper;
    private final ItemMapper itemMapper;
    private final ProductMapper productMapper;

    @Override
    public CartVO getCart(Integer accountId) {
        List<CartItem> cartItems = cartItemMapper.selectList(
                new LambdaQueryWrapper<CartItem>().eq(CartItem::getAccountId, accountId));
        return new CartVO(toVOList(cartItems));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CartVO addItem(Integer accountId, CartItemDTO dto) {
        // 查询商品和规格信息（校验存在性）
        Item item = itemMapper.selectById(dto.getItemid());
        if (item == null) {
            throw BusinessException.notFound("规格 " + dto.getItemid());
        }
        if (!"P".equals(item.getStatus())) {
            throw new BusinessException("该规格商品暂时无法购买");
        }

        // 检查是否已在购物车中
        CartItem existing = cartItemMapper.selectOne(
                new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getAccountId, accountId)
                        .eq(CartItem::getItemid, dto.getItemid()));
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + dto.getQuantity());
            cartItemMapper.update(existing, new LambdaUpdateWrapper<CartItem>()
                    .eq(CartItem::getAccountId, accountId)
                    .eq(CartItem::getItemid, dto.getItemid()));
        } else {
            CartItem cartItem = new CartItem();
            cartItem.setAccountId(accountId);
            cartItem.setItemid(dto.getItemid());
            cartItem.setQuantity(dto.getQuantity());
            cartItem.setAddedDate(LocalDateTime.now());
            cartItemMapper.insert(cartItem);
        }

        log.debug("用户 [{}] 添加商品到购物车: {}", accountId, dto.getItemid());
        return getCart(accountId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CartVO updateItem(Integer accountId, CartItemDTO dto) {
        CartItem existing = cartItemMapper.selectOne(
                new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getAccountId, accountId)
                        .eq(CartItem::getItemid, dto.getItemid()));
        if (existing == null) {
            throw BusinessException.notFound("购物车中的商品 " + dto.getItemid());
        }
        if (dto.getQuantity() <= 0) {
            cartItemMapper.delete(new LambdaQueryWrapper<CartItem>()
                    .eq(CartItem::getAccountId, accountId)
                    .eq(CartItem::getItemid, dto.getItemid()));
        } else {
            existing.setQuantity(dto.getQuantity());
            cartItemMapper.update(existing, new LambdaUpdateWrapper<CartItem>()
                    .eq(CartItem::getAccountId, accountId)
                    .eq(CartItem::getItemid, dto.getItemid()));
        }
        return getCart(accountId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CartVO removeItem(Integer accountId, String itemid) {
        cartItemMapper.delete(
                new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getAccountId, accountId)
                        .eq(CartItem::getItemid, itemid));
        return getCart(accountId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearCart(Integer accountId) {
        cartItemMapper.delete(
                new LambdaQueryWrapper<CartItem>().eq(CartItem::getAccountId, accountId));
    }

    /**
     * 将持久化实体转为 VO（补充商品名称、单价等信息）
     */
    private List<CartItemVO> toVOList(List<CartItem> cartItems) {
        return cartItems.stream().map(ci -> {
            Item item = itemMapper.selectById(ci.getItemid());
            if (item == null) return null;

            Product product = item.getProductid() != null
                    ? productMapper.selectById(item.getProductid()) : null;

            CartItemVO vo = new CartItemVO();
            vo.setItemid(item.getItemid());
            vo.setProductid(item.getProductid());
            vo.setProductName(product != null ? product.getName() : item.getProductid());
            vo.setAttr1(item.getAttr1());
            vo.setName(vo.getProductName() +
                    (item.getAttr1() != null ? " - " + item.getAttr1() : ""));
            vo.setListprice(item.getListprice());
            vo.setQuantity(ci.getQuantity());
            // 从商品描述 HTML 中提取图片 URL（历史数据格式，图片嵌在 <img> 标签中）
            if (product != null && product.getDescn() != null) {
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("src=\"([^\"]+)\"").matcher(product.getDescn());
                if (m.find()) {
                    String imgPath = m.group(1);
                    String filename = imgPath.replaceAll(".*/", "");
                    vo.setImage("/images/" + filename);
                }
            }
            return vo;
        }).filter(v -> v != null).collect(Collectors.toList());
    }
}
