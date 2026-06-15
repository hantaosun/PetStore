package com.petstore.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("coupon")
public class Coupon {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private String code;

    private String discountType;

    private BigDecimal discountValue;

    private BigDecimal minAmount;

    private Integer usageLimit;

    private Integer usedCount;

    private LocalDate expiryDate;

    private Integer isActive;

    private LocalDateTime createdAt;
}
