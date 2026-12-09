package com.example.takeaway.common;

/**
 * 业务异常：Service 发现业务规则不满足时直接抛出，由全局异常处理器转成 Result
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
