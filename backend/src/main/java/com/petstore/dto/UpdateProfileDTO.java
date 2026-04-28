package com.petstore.dto;

import lombok.Data;

/**
 * 更新偏好设置请求 DTO
 */
@Data
public class UpdateProfileDTO {

    private String langpref;

    private String favcategory;

    private Integer mylistopt;

    private Integer banneropt;
}
