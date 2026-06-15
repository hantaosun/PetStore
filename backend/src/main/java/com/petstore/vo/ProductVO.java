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

    /** 商品图片URL（从 descn 中提取的图片路径，转换为前端可用的 /images/xxx） */
    private String image;

    /** 商品图片列表（多张） */
    private List<String> images;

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
        if (product.getDescn() != null) {
            vo.setDesc(product.getDescn().replaceAll("<image[^>]*>", "").trim());
            // 从描述中提取图片路径
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("src=\"([^\"]+)\"").matcher(product.getDescn());
            if (m.find()) {
                String imgPath = m.group(1);
                String filename = imgPath.replaceAll(".*/", "");
                vo.setImage("/images/" + filename);
            }
        }
        return vo;
    }
}
