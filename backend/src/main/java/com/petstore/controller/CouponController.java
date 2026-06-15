package com.petstore.controller;

import com.petstore.common.Result;
import com.petstore.common.exception.BusinessException;
import com.petstore.entity.Coupon;
import com.petstore.mapper.CouponMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponMapper couponMapper;

    /**
     * 验证优惠码并返回折扣信息
     */
    @PostMapping("/validate")
    public Result<Map<String, Object>> validate(@RequestBody Map<String, Object> body) {
        String code = (String) body.get("code");
        BigDecimal orderAmount = new BigDecimal(body.get("orderAmount").toString());

        Coupon coupon = couponMapper.findByCode(code.toUpperCase());
        if (coupon == null) {
            throw new BusinessException(400, "优惠码无效或已过期");
        }
        if (coupon.getExpiryDate() != null && coupon.getExpiryDate().isBefore(LocalDate.now())) {
            throw new BusinessException(400, "优惠码已过期");
        }
        if (coupon.getUsedCount() >= coupon.getUsageLimit()) {
            throw new BusinessException(400, "优惠码已被抢光");
        }
        if (orderAmount.compareTo(coupon.getMinAmount()) < 0) {
            throw new BusinessException(400, "订单金额需满 ¥" + coupon.getMinAmount() + " 才能使用此优惠码");
        }

        // 计算折扣金额
        BigDecimal discount;
        if ("PERCENT".equals(coupon.getDiscountType())) {
            discount = orderAmount.multiply(coupon.getDiscountValue()).divide(new BigDecimal("100"));
        } else {
            discount = coupon.getDiscountValue();
        }
        // 折扣不超过订单金额
        if (discount.compareTo(orderAmount) > 0) {
            discount = orderAmount;
        }

        BigDecimal finalAmount = orderAmount.subtract(discount);

        return Result.success(Map.of(
                "code", coupon.getCode(),
                "discountType", coupon.getDiscountType(),
                "discountValue", coupon.getDiscountValue(),
                "discount", discount.doubleValue(),
                "finalAmount", finalAmount.doubleValue()
        ));
    }
}
