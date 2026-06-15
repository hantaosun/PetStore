package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petstore.entity.Supplier;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 供应商 Mapper
 */
@Mapper
public interface SupplierMapper extends BaseMapper<Supplier> {

    /**
     * 根据城市查询供应商
     */
    List<Supplier> findByCity(@Param("city") String city);

    /**
     * 根据状态查询供应商（AC=活跃）
     */
    List<Supplier> findByStatus(@Param("status") String status);

    /**
     * 分页搜索供应商（支持 name/city/phone 模糊搜索）
     */
    IPage<Supplier> searchSuppliers(IPage<Supplier> page, @Param("keyword") String keyword);
}
