package com.example.takeaway.exception;

import com.example.takeaway.common.ApiStatus;
import com.example.takeaway.common.BusinessException;
import com.example.takeaway.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常处理：所有异常都转换为标准 HTTP 状态码 + 统一 Result 响应体。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 业务异常：使用异常自带的状态码 */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusiness(BusinessException e) {
        ApiStatus status = e.getStatus();
        log.warn("业务异常[{}]: {}", status.getCode(), e.getMessage());
        return build(status, e.getMessage());
    }

    /** 唯一索引冲突：409 */
    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<Result<Void>> handleDuplicate(DuplicateKeyException e) {
        log.warn("唯一约束冲突: {}", e.getMessage());
        return build(ApiStatus.CONFLICT, "该账号已存在，请更换");
    }

    /** 参数校验失败：400 */
    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ResponseEntity<Result<Void>> handleValidation(Exception e) {
        String msg = "请求参数错误";
        if (e instanceof MethodArgumentNotValidException ex && ex.getBindingResult().getFieldError() != null) {
            msg = ex.getBindingResult().getFieldError().getDefaultMessage();
        } else if (e instanceof BindException ex && ex.getFieldError() != null) {
            msg = ex.getFieldError().getDefaultMessage();
        }
        return build(ApiStatus.BAD_REQUEST, msg);
    }

    /** 请求体格式、请求参数缺失或类型错误：400 */
    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<Result<Void>> handleBadRequest(Exception e) {
        log.warn("请求参数错误: {}", e.getMessage());
        return build(ApiStatus.BAD_REQUEST, "请求参数格式错误");
    }

    /** 静态资源或未知接口：404 */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Result<Void>> handleNoResource(NoResourceFoundException e) {
        return build(ApiStatus.NOT_FOUND, "接口或资源不存在");
    }

    /** 未匹配到 Controller：404 */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<Result<Void>> handleNoHandler(NoHandlerFoundException e) {
        return build(ApiStatus.NOT_FOUND, "接口不存在");
    }

    /** 请求方法不支持：405 */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Result<Void>> handleMethodNotAllowed(HttpRequestMethodNotSupportedException e) {
        return build(ApiStatus.METHOD_NOT_ALLOWED, "请求方法不支持");
    }

    /** Content-Type 不支持：415 */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Result<Void>> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException e) {
        return build(ApiStatus.UNSUPPORTED_MEDIA_TYPE, "请求格式不支持");
    }

    /** 参数错误兜底：400 */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Result<Void>> handleIllegalArgument(IllegalArgumentException e) {
        log.warn("参数错误: {}", e.getMessage());
        String msg = (e.getMessage() == null || e.getMessage().isBlank()) ? "请求参数错误" : e.getMessage();
        return build(ApiStatus.BAD_REQUEST, msg);
    }

    /** 未预期异常：500 */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleException(Exception e) {
        log.error("接口执行异常", e);
        return build(ApiStatus.INTERNAL_SERVER_ERROR, "服务器内部错误");
    }

    private ResponseEntity<Result<Void>> build(ApiStatus status, String msg) {
        return ResponseEntity.status(status.getCode()).body(Result.error(status, msg));
    }
}
