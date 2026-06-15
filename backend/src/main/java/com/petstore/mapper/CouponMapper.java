package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petstore.entity.Coupon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CouponMapper extends BaseMapper<Coupon> {

    @Select("SELECT * FROM coupon WHERE code = #{code} AND is_active = 1")
    Coupon findByCode(@Param("code") String code);
}
