package com.petstore.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
//退货申请
@Data
@TableName("return_request")
public class ReturnRequest {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer orderId;

    private Integer accountId;

    private String reason;

    private String status;

    private LocalDateTime createdAt;
}
