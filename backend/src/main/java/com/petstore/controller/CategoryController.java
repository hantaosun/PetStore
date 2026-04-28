package com.petstore.controller;

import com.petstore.common.Result;
import com.petstore.service.CategoryService;
import com.petstore.vo.CategoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分类控制器
 * 提供宠物分类的查询接口
 */
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * 获取所有分类列表（含横幅信息）
     * GET /api/categories
     */
    @GetMapping
    public Result<List<CategoryVO>> getAllCategories() {
        return Result.success(categoryService.getAllCategories());
    }

    /**
     * 根据ID获取单个分类详情
     * GET /api/categories/{catid}
     *
     * @param catid 分类ID（FISH/DOGS/CATS/BIRDS/REPTILES）
     */
    @GetMapping("/{catid}")
    public Result<CategoryVO> getCategoryById(@PathVariable String catid) {
        return Result.success(categoryService.getCategoryById(catid.toUpperCase()));
    }
}
