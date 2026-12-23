package com.example.takeaway.common;

/**
 * 统一返回结果：code 与 HTTP 状态码保持一致。
 */
public class Result<T> {

    private int code;
    private String msg;
    private T data;

    public static <T> Result<T> success() {
        return success("操作成功", null);
    }

    public static <T> Result<T> success(T data) {
        return success("操作成功", data);
    }

    public static <T> Result<T> success(String msg, T data) {
        return of(ApiStatus.SUCCESS, msg, data);
    }

    public static <T> Result<T> created(String msg, T data) {
        return of(ApiStatus.CREATED, msg, data);
    }

    public static <T> Result<T> created(T data) {
        return created("创建成功", data);
    }

    public static <T> Result<T> error(ApiStatus status, String msg) {
        return of(status, msg, null);
    }

    private static <T> Result<T> of(ApiStatus status, String msg, T data) {
        Result<T> result = new Result<>();
        result.code = status.getCode();
        result.msg = (msg == null || msg.isBlank()) ? status.getDefaultMessage() : msg;
        result.data = data;
        return result;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
