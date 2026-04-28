package com.petstore.service;

import com.petstore.common.PageResult;
import com.petstore.vo.ItemVO;
import com.petstore.vo.ProductVO;

/**
 * 商品服务接口
 */
public interface ProductService {

    /**
     * 分页查询商品列表
     *
     * @param keyword  搜索关键词（可选）
     * @param category 分类筛选（可选）
     * @param page     页码（0-based）
     * @param size     每页大小
     */
    PageResult<ProductVO> getProducts(String keyword, String category, int page, int size);

    /**
     * 根据分类ID查询商品列表（分页）
     */
    PageResult<ProductVO> getProductsByCategory(String catid, int page, int size);

    /**
     * 关键词搜索商品
     */
    PageResult<ProductVO> searchProducts(String keyword, int page, int size);

    /**
     * 根据商品ID获取详情（含规格列表和库存）
     *
     * @param productid 商品ID
     */
    ProductVO getProductById(String productid);

    /**
     * 根据规格ID获取规格详情
     *
     * @param itemid 规格ID
     */
    ItemVO getItemById(String itemid);
}
