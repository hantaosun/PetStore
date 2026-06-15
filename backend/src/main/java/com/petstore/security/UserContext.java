package com.petstore.security;

/**
 * 当前登录用户上下文
 * 使用 ThreadLocal 在同一请求线程内传递用户身份信息
 */
public class UserContext {

    private static final ThreadLocal<Integer> USER_HOLDER = new ThreadLocal<>();

    /** 设置当前用户（accountId） */
    public static void set(Integer accountId) {
        USER_HOLDER.set(accountId);
    }

    /** 获取当前用户（accountId），未登录时返回 null */
    public static Integer get() {
        return USER_HOLDER.get();
    }

    /** 清除当前用户（请求结束时必须调用，防止内存泄漏） */
    public static void remove() {
        USER_HOLDER.remove();
    }

    /** 判断当前请求是否已登录 */
    public static boolean isLoggedIn() {
        return USER_HOLDER.get() != null;
    }
}
