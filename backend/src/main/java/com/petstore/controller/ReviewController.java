package com.petstore.controller;

import com.petstore.common.PageResult;
import com.petstore.common.Result;
import com.petstore.dto.CreateReviewDTO;
import com.petstore.security.UserContext;
import com.petstore.service.ReviewService;
import com.petstore.vo.ReviewVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 评价控制器
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    /**
     * 创建评价
     * POST /api/reviews
     */
    @PostMapping("/reviews")
    public Result<ReviewVO> createReview(@Valid @RequestBody CreateReviewDTO dto) {
        Integer accountId = UserContext.get();
        return Result.success("评价发表成功", reviewService.createReview(accountId, dto));
    }

    /**
     * 获取商品评价列表
     * GET /api/products/{productid}/reviews?page=0&size=10
     */
    @GetMapping("/products/{productid}/reviews")
    public Result<PageResult<ReviewVO>> getProductReviews(
            @PathVariable String productid,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(reviewService.getProductReviews(productid, page, size));
    }

    /**
     * 检查当前用户是否可评价该商品
     * GET /api/reviews/check/{productid}
     */
    @GetMapping("/reviews/check/{productid}")
    public Result<Map<String, Boolean>> canReview(@PathVariable String productid) {
        Integer accountId = UserContext.get();
        boolean can = reviewService.canReview(accountId, productid);
        return Result.success(Map.of("canReview", can));
    }

    /**
     * 删除评价
     * DELETE /api/reviews/{id}
     */
    @DeleteMapping("/reviews/{id}")
    public Result<Void> deleteReview(@PathVariable Integer id) {
        Integer accountId = UserContext.get();
        reviewService.deleteReview(accountId, id);
        return Result.success("评价已删除", null);
    }
}
