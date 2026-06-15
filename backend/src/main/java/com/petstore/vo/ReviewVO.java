package com.petstore.vo;

import com.petstore.entity.ProductReview;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评价展示 VO
 */
@Data
public class ReviewVO {

    private Integer id;

    private String productid;

    private Integer accountId;

    private String username;

    private String avatarUrl;

    private Integer rating;

    private String content;

    private LocalDateTime createdAt;

    /** 评价总数 */
    private Long totalReviews;

    /** 平均评分 */
    private Double avgRating;

    public static ReviewVO from(ProductReview review, String username, String avatarUrl) {
        ReviewVO vo = new ReviewVO();
        vo.setId(review.getId());
        vo.setProductid(review.getProductid());
        vo.setAccountId(review.getAccountId());
        vo.setUsername(username);
        vo.setAvatarUrl(avatarUrl);
        vo.setRating(review.getRating());
        vo.setContent(review.getContent());
        vo.setCreatedAt(review.getCreatedAt());
        return vo;
    }
}
