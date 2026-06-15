package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petstore.entity.ReturnRequest;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ReturnRequestMapper extends BaseMapper<ReturnRequest> {
}
