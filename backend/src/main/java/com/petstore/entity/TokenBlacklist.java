package com.petstore.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("token_blacklist")
public class TokenBlacklist {
    private Long id;
    private String tokenHash;
    private LocalDateTime expiryDate;
    private LocalDateTime createdDate;
}
