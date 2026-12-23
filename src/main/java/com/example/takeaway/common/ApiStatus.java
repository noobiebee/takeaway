package com.example.takeaway.common;

import org.springframework.http.HttpStatus;

/**
 * 全项目统一状态码规范。
 *
 * <p>成功：200（查询/更新/登录等）、201（注册/新增菜品/下单）。</p>
 * <p>客户端错误：400 参数错误、401 未认证、403 无权限、404 资源不存在、
 * 405 方法不支持、409 资源冲突、415 请求格式不支持、422 业务校验失败、423 账号锁定。</p>
 * <p>服务端错误：500 未预期异常。</p>
 */
public enum ApiStatus {

    SUCCESS(HttpStatus.OK, "操作成功"),
    CREATED(HttpStatus.CREATED, "创建成功"),
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "请求参数错误"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "未登录或登录已失效"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "没有权限"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "资源不存在"),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "请求方法不支持"),
    CONFLICT(HttpStatus.CONFLICT, "资源冲突"),
    UNPROCESSABLE_ENTITY(HttpStatus.UNPROCESSABLE_ENTITY, "业务处理失败"),
    LOCKED(HttpStatus.LOCKED, "账号已锁定"),
    UNSUPPORTED_MEDIA_TYPE(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "请求格式不支持"),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "服务器内部错误");

    private final HttpStatus httpStatus;
    private final String defaultMessage;

    ApiStatus(HttpStatus httpStatus, String defaultMessage) {
        this.httpStatus = httpStatus;
        this.defaultMessage = defaultMessage;
    }

    public int getCode() {
        return httpStatus.value();
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
