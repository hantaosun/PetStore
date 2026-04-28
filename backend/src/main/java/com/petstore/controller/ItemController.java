package com.petstore.controller;

import com.petstore.common.Result;
import com.petstore.entity.Inventory;
import com.petstore.mapper.InventoryMapper;
import com.petstore.service.ProductService;
import com.petstore.vo.ItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 商品规格控制器
 * 提供单个规格详情和库存查询接口
 */
@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemController {

    private final ProductService productService;
    private final InventoryMapper inventoryMapper;

    /**
     * 根据规格ID获取规格详情（含库存）
     * GET /api/items/{itemid}
     */
    @GetMapping("/{itemid}")
    public Result<ItemVO> getItemById(@PathVariable String itemid) {
        return Result.success(productService.getItemById(itemid));
    }

    /**
     * 查询规格库存
     * GET /api/items/{itemid}/inventory
     */
    @GetMapping("/{itemid}/inventory")
    public Result<Integer> getInventory(@PathVariable String itemid) {
        Inventory inventory = inventoryMapper.selectById(itemid);
        int qty = inventory != null ? inventory.getQty() : 0;
        return Result.success(qty);
    }
}
