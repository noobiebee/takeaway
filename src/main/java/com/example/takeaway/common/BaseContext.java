package com.example.takeaway.common;

/**
 * 当前登录身份上下文（基于 ThreadLocal）
 *
 * 拦截器验签通过后把用户 id 写进来，Service/Controller 直接读取，
 * 不用把 id 一层层往下传，避免某层漏传导致越权。
 * 请求结束时必须清理，否则 Tomcat 复用线程时会读到上一个请求的身份。
 */
public class BaseContext {

    private static final ThreadLocal<Long> CURRENT_ID = new ThreadLocal<>();

    public static void setCurrentId(Long id) {
        CURRENT_ID.set(id);
    }

    public static Long getCurrentId() {
        return CURRENT_ID.get();
    }

    public static void clear() {
        CURRENT_ID.remove();
    }
}
