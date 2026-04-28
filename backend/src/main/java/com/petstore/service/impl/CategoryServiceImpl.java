package com.petstore.service.impl;

import com.petstore.common.exception.BusinessException;
import com.petstore.entity.Bannerdata;
import com.petstore.entity.Category;
import com.petstore.mapper.BannerdataMapper;
import com.petstore.mapper.CategoryMapper;
import com.petstore.service.CategoryService;
import com.petstore.vo.CategoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 分类服务实现
 */
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final BannerdataMapper bannerdataMapper;

    @Override
    public List<CategoryVO> getAllCategories() {
        // 查询所有分类
        List<Category> categories = categoryMapper.selectList(null);

        // 查询所有横幅数据，转为 Map<catid, bannerdata>
        Map<String, Bannerdata> bannerMap = bannerdataMapper.selectList(null)
                .stream()
                .collect(Collectors.toMap(Bannerdata::getFavcategory, b -> b));

        return categories.stream()
                .map(cat -> CategoryVO.from(cat, bannerMap.get(cat.getCatid())))
                .collect(Collectors.toList());
    }

    @Override
    public CategoryVO getCategoryById(String catid) {
        Category category = categoryMapper.selectById(catid);
        if (category == null) {
            throw BusinessException.notFound("分类 " + catid);
        }
        Bannerdata bannerdata = bannerdataMapper.selectById(catid);
        return CategoryVO.from(category, bannerdata);
    }
}
