package com.petstore.config;

import com.petstore.mapper.TokenBlacklistMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TokenBlacklistCleanupTask {

    private final TokenBlacklistMapper tokenBlacklistMapper;

    @Scheduled(fixedDelay = 86400000) // 每天执行一次
    public void cleanupExpiredTokens() {
        int deleted = tokenBlacklistMapper.deleteExpired();
        if (deleted > 0) {
            log.info("清理了 {} 条过期的 Token 黑名单记录", deleted);
        }
    }
}
