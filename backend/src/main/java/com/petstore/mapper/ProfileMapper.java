package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petstore.entity.Profile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户偏好 Mapper
 */
@Mapper
public interface ProfileMapper extends BaseMapper<Profile> {

    /**
     * 根据喜欢的分类查询所有偏好该分类的用户
     */
    List<Profile> findByFavCategory(@Param("favcategory") String favcategory);

    /**
     * 根据语言偏好查询用户
     */
    List<Profile> findByLangpref(@Param("langpref") String langpref);

    /**
     * 分页搜索用户偏好（支持 userid/favcategory 模糊搜索）
     */
    IPage<Profile> searchProfiles(IPage<Profile> page, @Param("keyword") String keyword);
}
