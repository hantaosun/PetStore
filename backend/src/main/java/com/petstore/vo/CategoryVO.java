package com.petstore.vo;

import com.petstore.entity.Bannerdata;
import com.petstore.entity.Category;
import lombok.Data;

/**
 * 分类展示 VO
 */
@Data
public class CategoryVO {

    private String catid;

    private String name;

    /** 描述（含图片HTML标签） */
    private String descn;

    /** 横幅图片HTML */
    private String bannername;

    /**
     * 从 Category + Bannerdata 构造
     */
    public static CategoryVO from(Category category, Bannerdata bannerdata) {
        CategoryVO vo = new CategoryVO();
        vo.setCatid(category.getCatid());
        vo.setName(category.getName());
        vo.setDescn(category.getDescn());
        vo.setBannername(bannerdata != null ? bannerdata.getBannername() : null);
        return vo;
    }
}
