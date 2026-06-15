package com.petstore.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petstore.common.Result;
import com.petstore.common.exception.BusinessException;
import com.petstore.entity.StockNotification;
import com.petstore.mapper.StockNotificationMapper;
import com.petstore.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class StockNotificationController {

    private final StockNotificationMapper notificationMapper;

    /**
     * 订阅到货通知
     */
    @PostMapping("/stock/{itemid}")
    public Result<Void> subscribe(@PathVariable String itemid) {
        Integer accountId = UserContext.get();
        StockNotification existing = notificationMapper.selectOne(
                new LambdaQueryWrapper<StockNotification>()
                        .eq(StockNotification::getAccountId, accountId)
                        .eq(StockNotification::getItemid, itemid));
        if (existing != null) {
            throw new BusinessException(400, "已订阅过该商品的到货通知");
        }
        StockNotification sn = new StockNotification();
        sn.setAccountId(accountId);
        sn.setItemid(itemid);
        sn.setNotified(0);
        notificationMapper.insert(sn);
        return Result.success("已订阅到货通知", null);
    }

    /**
     * 检查是否已订阅
     */
    @GetMapping("/stock/check/{itemid}")
    public Result<Map<String, Boolean>> check(@PathVariable String itemid) {
        Integer accountId = UserContext.get();
        StockNotification existing = notificationMapper.selectOne(
                new LambdaQueryWrapper<StockNotification>()
                        .eq(StockNotification::getAccountId, accountId)
                        .eq(StockNotification::getItemid, itemid));
        return Result.success(Map.of("subscribed", existing != null));
    }
}
