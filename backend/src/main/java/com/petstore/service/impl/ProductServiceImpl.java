package com.petstore.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petstore.common.PageResult;
import com.petstore.common.exception.BusinessException;
import com.petstore.entity.Inventory;
import com.petstore.entity.Item;
import com.petstore.entity.Product;
import com.petstore.mapper.InventoryMapper;
import com.petstore.mapper.ItemMapper;
import com.petstore.mapper.ProductImageMapper;
import com.petstore.mapper.ProductMapper;
import com.petstore.service.ProductService;
import com.petstore.vo.ItemVO;
import com.petstore.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品服务实现
 */
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final ItemMapper itemMapper;
    private final InventoryMapper inventoryMapper;
    private final ProductImageMapper productImageMapper;

    @Override
    public PageResult<ProductVO> getProducts(String keyword, String category, int page, int size) {
        Page<Product> pageParam = new Page<>(page + 1L, size);
        IPage<Product> result;

        if (StringUtils.hasText(keyword) || StringUtils.hasText(category)) {
            result = productMapper.searchByKeywordAndCategory(pageParam,
                    StringUtils.hasText(keyword) ? keyword : null,
                    StringUtils.hasText(category) ? category : null);
        } else {
            result = productMapper.selectPage(pageParam, null);
        }

        List<ProductVO> voList = result.getRecords().stream()
                .map(p -> buildProductVO(p, true))
                .collect(Collectors.toList());
        return new PageResult<>(voList, result.getTotal(), page, size);
    }

    @Override
    public PageResult<ProductVO> getProductsByCategory(String catid, int page, int size) {
        Page<Product> pageParam = new Page<>(page + 1L, size);
        IPage<Product> result = productMapper.findByCategory(pageParam, catid);
        List<ProductVO> voList = result.getRecords().stream()
                .map(p -> buildProductVO(p, true))
                .collect(Collectors.toList());
        return new PageResult<>(voList, result.getTotal(), page, size);
    }

    @Override
    public PageResult<ProductVO> searchProducts(String keyword, int page, int size) {
        Page<Product> pageParam = new Page<>(page + 1L, size);
        IPage<Product> result = productMapper.searchByKeywordAndCategory(pageParam, keyword, null);
        List<ProductVO> voList = result.getRecords().stream()
                .map(p -> buildProductVO(p, true))
                .collect(Collectors.toList());
        return new PageResult<>(voList, result.getTotal(), page, size);
    }

    @Override
    public ProductVO getProductById(String productid) {
        Product product = productMapper.selectById(productid);
        if (product == null) {
            throw BusinessException.notFound("商品 " + productid);
        }
        return buildProductVO(product, true);
    }

    @Override
    public ItemVO getItemById(String itemid) {
        Item item = itemMapper.selectById(itemid);
        if (item == null) {
            throw BusinessException.notFound("规格 " + itemid);
        }
        ItemVO vo = ItemVO.from(item);
        // 附加库存信息
        Inventory inventory = inventoryMapper.selectById(itemid);
        vo.setInventory(inventory != null ? inventory.getQty() : 0);
        return vo;
    }

    /**
     * 构建 ProductVO，按需加载规格列表
     *
     * @param loadItems 是否加载规格列表（列表页不需要，详情页需要）
     */
    private ProductVO buildProductVO(Product product, boolean loadItems) {
        ProductVO vo = ProductVO.from(product);
        // 加载图片列表
        vo.setImages(productImageMapper.findImageUrlsByProductId(product.getProductid()));
        if (loadItems) {
            // 单次 JOIN 查询查出所有在售规格及库存，避免 N+1 问题
            List<Item> items = itemMapper.findByProductIdWithInventory(product.getProductid());
            List<ItemVO> itemVOs = items.stream().map(item -> {
                ItemVO itemVO = ItemVO.from(item);
                itemVO.setInventory(item.getInventory() != null ? item.getInventory() : 0);
                return itemVO;
            }).collect(Collectors.toList());
            vo.setItems(itemVOs);
        }
        return vo;
    }
}
