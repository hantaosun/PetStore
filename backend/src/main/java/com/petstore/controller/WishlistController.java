package com.petstore.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petstore.common.PageResult;
import com.petstore.common.Result;
import com.petstore.common.exception.BusinessException;
import com.petstore.entity.Product;
import com.petstore.entity.WishlistItem;
import com.petstore.mapper.WishlistMapper;
import com.petstore.security.UserContext;
import com.petstore.service.ProductService;
import com.petstore.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 心愿单控制器
 */
@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistMapper wishlistMapper;
    private final ProductService productService;

    /**
     * 添加收藏
     * POST /api/wishlist/{productid}
     */
    @PostMapping("/{productid}")
    public Result<Void> add(@PathVariable String productid) {
        Integer accountId = UserContext.get();
        if (wishlistMapper.exists(accountId, productid)) {
            throw new BusinessException(400, "已收藏过该商品");
        }
        WishlistItem item = new WishlistItem();
        item.setAccountId(accountId);
        item.setProductid(productid);
        wishlistMapper.insert(item);
        return Result.success("已加入心愿单", null);
    }

    /**
     * 取消收藏
     * DELETE /api/wishlist/{productid}
     */
    @DeleteMapping("/{productid}")
    public Result<Void> remove(@PathVariable String productid) {
        Integer accountId = UserContext.get();
        wishlistMapper.delete(new LambdaQueryWrapper<WishlistItem>()
                .eq(WishlistItem::getAccountId, accountId)
                .eq(WishlistItem::getProductid, productid));
        return Result.success("已取消收藏", null);
    }

    /**
     * 我的心愿单
     * GET /api/wishlist?page=0&size=12
     */
    @GetMapping
    public Result<PageResult<ProductVO>> getWishlist(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        Integer accountId = UserContext.get();
        Page<Product> pageParam = new Page<>(page + 1L, size);
        var result = wishlistMapper.findWishlistProducts(pageParam, accountId);
        List<ProductVO> voList = result.getRecords().stream()
                .map(p -> productService.getProductById(p.getProductid()))
                .collect(Collectors.toList());
        return Result.success(new PageResult<>(voList, result.getTotal(), page, size));
    }

    /**
     * 检查某商品是否已收藏
     * GET /api/wishlist/check/{productid}
     */
    @GetMapping("/check/{productid}")
    public Result<Map<String, Boolean>> check(@PathVariable String productid) {
        Integer accountId = UserContext.get();
        return Result.success(Map.of("favorited", wishlistMapper.exists(accountId, productid)));
    }
}
