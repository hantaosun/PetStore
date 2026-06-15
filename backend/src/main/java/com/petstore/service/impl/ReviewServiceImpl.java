package com.petstore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petstore.common.PageResult;
import com.petstore.common.exception.BusinessException;
import com.petstore.dto.CreateReviewDTO;
import com.petstore.entity.Account;
import com.petstore.entity.ProductReview;
import com.petstore.mapper.AccountMapper;
import com.petstore.mapper.ProductReviewMapper;
import com.petstore.service.ReviewService;
import com.petstore.vo.ReviewVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 评价服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ProductReviewMapper reviewMapper;
    private final AccountMapper accountMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReviewVO createReview(Integer accountId, CreateReviewDTO dto) {
        // 校验是否购买过
        if (!reviewMapper.hasPurchased(accountId, dto.getProductid())) {
            throw new BusinessException(400, "您尚未购买该商品，无法评价");
        }

        // 校验是否已评价该商品（每人每商品只能评价一次）
        ProductReview existing = reviewMapper.selectOne(
                new LambdaQueryWrapper<ProductReview>()
                        .eq(ProductReview::getAccountId, accountId)
                        .eq(ProductReview::getProductid, dto.getProductid()));
        if (existing != null) {
            throw new BusinessException(400, "您已评价过该商品");
        }

        ProductReview review = new ProductReview();
        review.setProductid(dto.getProductid());
        review.setAccountId(accountId);
        review.setOrderId(dto.getOrderId());
        review.setRating(dto.getRating());
        review.setContent(dto.getContent() != null ? dto.getContent() : "");
        reviewMapper.insert(review);

        Account account = accountMapper.selectById(accountId);
        String username = account != null ? account.getUsername() : ("user_" + accountId);
        String avatarUrl = account != null ? account.getAvatarUrl() : null;
        log.info("用户 [{}] 对商品 [{}] 发表评价，评分: {}", accountId, dto.getProductid(), dto.getRating());
        return ReviewVO.from(review, username, avatarUrl);
    }

    @Override
    public PageResult<ReviewVO> getProductReviews(String productid, int page, int size) {
        Page<ProductReview> pageParam = new Page<>(page + 1L, size);
        IPage<ProductReview> result = reviewMapper.findByProductId(pageParam, productid);

        // 批量查询账户信息
        Map<Integer, Account> accountMap = result.getRecords().stream()
                .map(r -> accountMapper.selectById(r.getAccountId()))
                .filter(a -> a != null)
                .collect(Collectors.toMap(Account::getId, a -> a, (a, b) -> a));

        List<ReviewVO> voList = result.getRecords().stream()
                .map(r -> {
                    Account acc = accountMap.get(r.getAccountId());
                    String uname = acc != null ? acc.getUsername() : ("user_" + r.getAccountId());
                    String av = acc != null ? acc.getAvatarUrl() : null;
                    return ReviewVO.from(r, uname, av);
                })
                .collect(Collectors.toList());

        // 补充统计信息
        Long totalReviews = reviewMapper.countByProductId(productid);
        Double avgRating = reviewMapper.getAvgRating(productid);

        PageResult<ReviewVO> pageResult = new PageResult<>(voList, result.getTotal(), page, size);
        // 将统计信息附加到第一个元素（如果存在）
        if (!voList.isEmpty()) {
            voList.forEach(v -> {
                v.setTotalReviews(totalReviews);
                v.setAvgRating(avgRating);
            });
        }
        return pageResult;
    }

    @Override
    public boolean canReview(Integer accountId, String productid) {
        return reviewMapper.hasPurchased(accountId, productid);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReview(Integer accountId, Integer reviewId) {
        ProductReview review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw BusinessException.notFound("评价");
        }
        if (!review.getAccountId().equals(accountId)) {
            throw BusinessException.forbidden();
        }
        reviewMapper.deleteById(reviewId);
        log.info("用户 [{}] 删除评价 [{}]", accountId, reviewId);
    }
}
