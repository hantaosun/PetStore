package com.petstore.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 购物车操作请求 DTO
 */
@Data
public class CartItemDTO {

    @NotBlank(message = "规格ID不能为空")
    private String itemid;

    @Min(value = 1, message = "数量至少为1")
    private Integer quantity = 1;
}
