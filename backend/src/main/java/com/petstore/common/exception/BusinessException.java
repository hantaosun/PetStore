package com.petstore.common.exception;

import lombok.Getter;

/**
 * 业务逻辑异常（预期的业务错误，不会触发 500）
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        super(message);
        this.code = 400;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    // ===== 常见业务异常工厂方法 =====

    public static BusinessException notFound(String resource) {
        return new BusinessException(404, resource + " 不存在");
    }

    public static BusinessException unauthorized() {
        return new BusinessException(401, "请先登录");
    }

    public static BusinessException forbidden() {
        return new BusinessException(403, "无权限执行此操作");
    }

    public static BusinessException badRequest(String message) {
        return new BusinessException(400, message);
    }
}
