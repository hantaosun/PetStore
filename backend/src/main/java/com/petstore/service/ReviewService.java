package com.petstore.service;

import com.petstore.common.PageResult;
import com.petstore.dto.CreateReviewDTO;
import com.petstore.vo.ReviewVO;

/**
 * 评价服务接口
 */
public interface ReviewService {

    /**
     * 创建评价
     */
    ReviewVO createReview(Integer accountId, CreateReviewDTO dto);

    /**
     * 获取商品评价列表（分页）
     */
    PageResult<ReviewVO> getProductReviews(String productid, int page, int size);

    /**
     * 检查用户是否可评价某商品（是否购买过）
     */
    boolean canReview(Integer accountId, String productid);

    /**
     * 删除评价
     */
    void deleteReview(Integer accountId, Integer reviewId);
}
