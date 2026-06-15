package com.petstore.controller;

import com.petstore.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 系统配置控制器
 */
@RestController
@RequestMapping("/api/config")
public class ConfigController {

    @Value("${app.free-shipping-threshold:99.00}")
    private BigDecimal freeShippingThreshold;

    /**
     * 获取公开配置
     */
    @GetMapping("/public")
    public Result<Map<String, Object>> getPublicConfig() {
        return Result.success(Map.of(
                "freeShippingThreshold", freeShippingThreshold
        ));
    }
}
