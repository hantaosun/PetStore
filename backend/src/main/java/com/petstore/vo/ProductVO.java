package com.petstore.vo;

import com.petstore.entity.Product;
import lombok.Data;

import java.util.List;

/**
 * 商品展示 VO（包含规格列表）
 */
@Data
public class ProductVO {

    private String productid;

    private String category;

    private String name;

    /** 完整描述（含图片HTML标签） */
    private String descn;

    /** 纯文本描述（去除HTML标签后） */
    private String desc;

    /** 商品下的规格列表 */
    private List<ItemVO> items;

    /**
     * 从 Product 实体构造
     */
    public static ProductVO from(Product product) {
        ProductVO vo = new ProductVO();
        vo.setProductid(product.getProductid());
        vo.setCategory(product.getCategory());
        vo.setName(product.getName());
        vo.setDescn(product.getDescn());
        // 解析纯文字描述（去除 <image src="..."> 标签）
        if (product.getDescn() != null) {
            vo.setDesc(product.getDescn().replaceAll("<image[^>]*>", "").trim());
        }
        return vo;
    }
}
