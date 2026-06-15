package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petstore.entity.Product;
import com.petstore.entity.WishlistItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 心愿单 Mapper
 */
@Mapper
public interface WishlistMapper extends BaseMapper<WishlistItem> {

    /**
     * 分页查询用户收藏的商品
     */
    @Select("SELECT p.* FROM wishlist w " +
            "JOIN product p ON w.productid = p.productid " +
            "WHERE w.account_id = #{accountId} " +
            "ORDER BY w.created_at DESC")
    IPage<Product> findWishlistProducts(Page<Product> page, @Param("accountId") Integer accountId);

    /**
     * 查询是否已收藏
     */
    @Select("SELECT COUNT(*) > 0 FROM wishlist WHERE account_id = #{accountId} AND productid = #{productid}")
    boolean exists(@Param("accountId") Integer accountId, @Param("productid") String productid);

    /**
     * 收藏数量
     */
    @Select("SELECT COUNT(*) FROM wishlist WHERE account_id = #{accountId}")
    Long countByAccount(@Param("accountId") Integer accountId);
}
