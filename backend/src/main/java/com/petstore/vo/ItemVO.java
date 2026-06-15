package com.petstore.vo;

import com.petstore.entity.Item;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品规格（SKU）展示 VO
 */
@Data
public class ItemVO {

    private String itemid;
    private String productid;
    private BigDecimal listprice;
    private BigDecimal unitcost;
    private Integer supplier;
    private String status;
    private String attr1;
    private String attr2;
    private String attr3;

    /** 促销价格（NULL 表示无促销） */
    private BigDecimal discountPrice;

    /** 当前库存数量 */
    private Integer inventory;

    public static ItemVO from(Item item) {
        ItemVO vo = new ItemVO();
        vo.setItemid(item.getItemid());
        vo.setProductid(item.getProductid());
        vo.setListprice(item.getListprice());
        vo.setDiscountPrice(item.getDiscountPrice());
        vo.setUnitcost(item.getUnitcost());
        vo.setSupplier(item.getSupplier());
        vo.setStatus(item.getStatus());
        vo.setAttr1(item.getAttr1());
        vo.setAttr2(item.getAttr2());
        vo.setAttr3(item.getAttr3());
        return vo;
    }
}
