package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petstore.entity.ProductReview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 商品评价 Mapper
 */
@Mapper
public interface ProductReviewMapper extends BaseMapper<ProductReview> {

    /**
     * 分页查询某商品的评价（按时间倒序）
     */
    @Select("SELECT r.* FROM product_review r " +
            "WHERE r.productid = #{productid} " +
            "ORDER BY r.created_at DESC")
    IPage<ProductReview> findByProductId(Page<ProductReview> page, @Param("productid") String productid);

    /**
     * 查询某用户是否购买过某商品（有已完成的订单）
     */
    @Select("SELECT COUNT(*) > 0 FROM orders o " +
            "JOIN lineitem li ON o.orderid = li.orderid " +
            "JOIN item i ON li.itemid = i.itemid " +
            "WHERE o.account_id = #{accountId} AND i.productid = #{productid}")
    boolean hasPurchased(@Param("accountId") Integer accountId, @Param("productid") String productid);

    /**
     * 计算某商品的平均评分
     */
    @Select("SELECT COALESCE(AVG(rating), 0) FROM product_review WHERE productid = #{productid}")
    Double getAvgRating(@Param("productid") String productid);

    /**
     * 统计某商品的评价数量
     */
    @Select("SELECT COUNT(*) FROM product_review WHERE productid = #{productid}")
    Long countByProductId(@Param("productid") String productid);
}
