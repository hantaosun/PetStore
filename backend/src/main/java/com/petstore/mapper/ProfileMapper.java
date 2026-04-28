package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petstore.entity.Profile;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户偏好 Mapper
 */
@Mapper
public interface ProfileMapper extends BaseMapper<Profile> {
}
