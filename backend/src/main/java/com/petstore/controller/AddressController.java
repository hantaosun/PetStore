package com.petstore.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.petstore.common.Result;
import com.petstore.common.exception.BusinessException;
import com.petstore.entity.Address;
import com.petstore.mapper.AddressMapper;
import com.petstore.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 收货地址簿控制器
 */
@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressMapper addressMapper;

    /**
     * 获取当前用户的所有地址
     */
    @GetMapping
    public Result<List<Address>> getAll() {
        Integer accountId = UserContext.get();
        List<Address> list = addressMapper.selectList(
                new LambdaQueryWrapper<Address>()
                        .eq(Address::getAccountId, accountId)
                        .orderByDesc(Address::getIsDefault)
                        .orderByDesc(Address::getCreatedAt));
        return Result.success(list);
    }

    /**
     * 添加地址
     */
    @PostMapping
    @Transactional(rollbackFor = Exception.class)
    public Result<Address> add(@RequestBody Address address) {
        Integer accountId = UserContext.get();
        address.setId(null);
        address.setAccountId(accountId);
        if (address.getCountry() == null) address.setCountry("China");
        if (address.getIsDefault() == null) address.setIsDefault(0);

        // 如果设为默认，取消其他默认地址
        if (address.getIsDefault() == 1) {
            addressMapper.update(null, new LambdaUpdateWrapper<Address>()
                    .eq(Address::getAccountId, accountId)
                    .set(Address::getIsDefault, 0));
        }
        addressMapper.insert(address);
        return Result.success("地址已添加", address);
    }

    /**
     * 更新地址
     */
    @PutMapping("/{id}")
    @Transactional(rollbackFor = Exception.class)
    public Result<Address> update(@PathVariable Integer id, @RequestBody Address address) {
        Integer accountId = UserContext.get();
        Address existing = addressMapper.selectById(id);
        if (existing == null || !existing.getAccountId().equals(accountId)) {
            throw BusinessException.notFound("地址");
        }

        address.setId(id);
        address.setAccountId(accountId);
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            addressMapper.update(null, new LambdaUpdateWrapper<Address>()
                    .eq(Address::getAccountId, accountId)
                    .set(Address::getIsDefault, 0));
        }
        addressMapper.updateById(address);
        return Result.success("地址已更新", address);
    }

    /**
     * 删除地址
     */
    @DeleteMapping("/{id}")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> delete(@PathVariable Integer id) {
        Integer accountId = UserContext.get();
        Address existing = addressMapper.selectById(id);
        if (existing == null || !existing.getAccountId().equals(accountId)) {
            throw BusinessException.notFound("地址");
        }
        addressMapper.deleteById(id);
        return Result.success("地址已删除", null);
    }
}
