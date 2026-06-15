package com.petstore.controller;

import com.petstore.common.Result;
import com.petstore.dto.CartItemDTO;
import com.petstore.security.UserContext;
import com.petstore.service.CartService;
import com.petstore.vo.CartVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 购物车控制器
 * 所有接口均需要 JWT 认证（已在 WebMvcConfig 中配置拦截器）
 */
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /**
     * 获取当前用户购物车
     * GET /api/cart
     */
    @GetMapping
    public Result<CartVO> getCart() {
        Integer accountId = UserContext.get();
        return Result.success(cartService.getCart(accountId));
    }

    /**
     * 添加商品到购物车
     * POST /api/cart/add
     *
     * @param dto {itemid, quantity}
     */
    @PostMapping("/add")
    public Result<CartVO> addItem(@Valid @RequestBody CartItemDTO dto) {
        Integer accountId = UserContext.get();
        return Result.success("已添加到购物车", cartService.addItem(accountId, dto));
    }

    /**
     * 更新购物车商品数量
     * PUT /api/cart/update
     *
     * @param dto {itemid, quantity}（quantity=0 时删除该商品）
     */
    @PutMapping("/update")
    public Result<CartVO> updateItem(@Valid @RequestBody CartItemDTO dto) {
        Integer accountId = UserContext.get();
        return Result.success(cartService.updateItem(accountId, dto));
    }

    /**
     * 删除购物车中的指定商品
     * DELETE /api/cart/remove/{itemid}
     */
    @DeleteMapping("/remove/{itemid}")
    public Result<CartVO> removeItem(@PathVariable String itemid) {
        Integer accountId = UserContext.get();
        return Result.success(cartService.removeItem(accountId, itemid));
    }

    /**
     * 清空购物车
     * DELETE /api/cart/clear
     */
    @DeleteMapping("/clear")
    public Result<Void> clearCart() {
        Integer accountId = UserContext.get();
        cartService.clearCart(accountId);
        return Result.success("购物车已清空", null);
    }
}
