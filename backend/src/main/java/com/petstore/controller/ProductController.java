package com.petstore.controller;

import com.petstore.common.PageResult;
import com.petstore.common.Result;
import com.petstore.service.ProductService;
import com.petstore.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 商品控制器
 * 提供商品列表、详情、搜索等接口
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * 商品列表（支持关键词搜索和分类筛选）
     * GET /api/products?keyword=xxx&category=FISH&page=0&size=12
     */
    @GetMapping
    public Result<PageResult<ProductVO>> getProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return Result.success(productService.getProducts(keyword, category, page, size));
    }

    /**
     * 根据分类ID查询商品（分页）
     * GET /api/products/category/{catid}?page=0&size=12
     */
    @GetMapping("/category/{catid}")
    public Result<PageResult<ProductVO>> getProductsByCategory(
            @PathVariable String catid,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return Result.success(productService.getProductsByCategory(catid.toUpperCase(), page, size));
    }

    /**
     * 关键词搜索商品
     * GET /api/products/search?keyword=fish&page=0&size=12
     */
    @GetMapping("/search")
    public Result<PageResult<ProductVO>> searchProducts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return Result.success(productService.searchProducts(keyword, page, size));
    }

    /**
     * 根据商品ID获取商品详情（含规格列表和库存）
     * GET /api/products/{productid}
     */
    @GetMapping("/{productid}")
    public Result<ProductVO> getProductById(@PathVariable String productid) {
        return Result.success(productService.getProductById(productid));
    }
}
