package com.petstore.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petstore.common.Result;
import com.petstore.common.exception.BusinessException;
import com.petstore.entity.ReturnRequest;
import com.petstore.mapper.ReturnRequestMapper;
import com.petstore.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/returns")
@RequiredArgsConstructor
public class ReturnRequestController {

    private final ReturnRequestMapper returnRequestMapper;

    /**
     * 申请退货
     */
    @PostMapping
    @Transactional(rollbackFor = Exception.class)
    public Result<ReturnRequest> create(@RequestBody Map<String, Object> body) {
        Integer accountId = UserContext.get();
        int orderId = Integer.parseInt(body.get("orderId").toString());
        String reason = (String) body.get("reason");

        // 检查是否已申请
        ReturnRequest existing = returnRequestMapper.selectOne(
                new LambdaQueryWrapper<ReturnRequest>()
                        .eq(ReturnRequest::getOrderId, orderId)
                        .eq(ReturnRequest::getAccountId, accountId));
        if (existing != null) {
            throw new BusinessException(400, "已提交过退货申请");
        }

        ReturnRequest rr = new ReturnRequest();
        rr.setOrderId(orderId);
        rr.setAccountId(accountId);
        rr.setReason(reason);
        rr.setStatus("P");
        returnRequestMapper.insert(rr);
        return Result.success("退货申请已提交", rr);
    }

    /**
     * 查看我的退货申请
     */
    @GetMapping
    public Result<List<ReturnRequest>> getMyReturns() {
        Integer accountId = UserContext.get();
        List<ReturnRequest> list = returnRequestMapper.selectList(
                new LambdaQueryWrapper<ReturnRequest>()
                        .eq(ReturnRequest::getAccountId, accountId)
                        .orderByDesc(ReturnRequest::getCreatedAt));
        return Result.success(list);
    }

    /**
     * 检查订单是否已申请退货
     */
    @GetMapping("/check/{orderId}")
    public Result<Map<String, Object>> check(@PathVariable Integer orderId) {
        Integer accountId = UserContext.get();
        ReturnRequest existing = returnRequestMapper.selectOne(
                new LambdaQueryWrapper<ReturnRequest>()
                        .eq(ReturnRequest::getOrderId, orderId)
                        .eq(ReturnRequest::getAccountId, accountId));
        return Result.success(Map.of("hasReturn", existing != null, "status", existing != null ? existing.getStatus() : null));
    }
}
