package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petstore.entity.ProductImage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ProductImageMapper extends BaseMapper<ProductImage> {

    @Select("SELECT image_url FROM product_image WHERE productid = #{productid} ORDER BY sort_order")
    List<String> findImageUrlsByProductId(@Param("productid") String productid);
}
