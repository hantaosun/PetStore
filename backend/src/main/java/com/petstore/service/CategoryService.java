package com.petstore.service;

import com.petstore.vo.CategoryVO;

import java.util.List;

/**
 * 分类服务接口
 */
public interface CategoryService {

    /**
     * 获取所有宠物分类（含横幅信息）
     */
    List<CategoryVO> getAllCategories();

    /**
     * 根据 ID 获取单个分类
     *
     * @param catid 分类ID（FISH/DOGS/CATS/BIRDS/REPTILES）
     */
    CategoryVO getCategoryById(String catid);
}
