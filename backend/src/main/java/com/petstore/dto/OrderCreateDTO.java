package com.petstore.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 创建订单请求 DTO
 */
@Data
public class OrderCreateDTO {

    // ===== 收货信息 =====

    @NotBlank(message = "收货人姓名不能为空")
    private String shiptofirstname;

    private String shiptolastname;

    @NotBlank(message = "收货地址不能为空")
    private String shipaddr1;

    private String shipaddr2;

    @NotBlank(message = "收货城市不能为空")
    private String shipcity;

    private String shipstate;

    private String shipzip;

    private String shipcountry;

    // ===== 账单信息 =====

    private String billtofirstname;
    private String billtolastname;

    @NotBlank(message = "账单地址不能为空")
    private String billaddr1;

    private String billaddr2;
    private String billcity;
    private String billstate;
    private String billzip;
    private String billcountry;

    // ===== 配送与支付 =====

    @NotBlank(message = "请选择配送方式")
    private String courier;

    @NotBlank(message = "信用卡号不能为空")
    private String creditcard;

    @NotBlank(message = "有效期不能为空")
    private String exprdate;

    @NotBlank(message = "请选择支付方式")
    private String cardtype;

    private String locale = "zh_CN";

    /** 优惠码（可选） */
    private String couponCode;

    /** 折扣金额（前端计算，后端校验） */
    private Double discount;
}
