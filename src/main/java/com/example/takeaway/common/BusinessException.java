package com.example.takeaway.common;

/**
 * 业务异常：携带对应的标准状态码，由全局异常处理器统一返回。
 */
public class BusinessException extends RuntimeException {

    private final ApiStatus status;

    public BusinessException(String message) {
        this(ApiStatus.UNPROCESSABLE_ENTITY, message);
    }

    public BusinessException(ApiStatus status, String message) {
        super(message);
        this.status = status;
    }

    public ApiStatus getStatus() {
        return status;
    }
}
