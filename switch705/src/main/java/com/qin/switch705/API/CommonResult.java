package com.qin.switch705.API;

import lombok.Data;
import org.springframework.web.bind.annotation.RestController;

@Data
public class CommonResult<T> {

    private long code;
    private String message;
    private T data;

    protected CommonResult(long code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }
    public long getCode() {
        return code;
    }

    public void setCode(long code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
    public static <T> CommonResult<T> success(T data) {
        return new CommonResult<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), data);
    }

    public static <T> CommonResult<T> success(T data, String message) {
        return new CommonResult<>(ResultCode.SUCCESS.getCode(), message, data);
    }

    public static <T> CommonResult<T> success(String message) {
        return new CommonResult<>(ResultCode.SUCCESS.getCode(), message, null);
    }

    public static <T> CommonResult<T> fail(ResultCode errorCode) {
        return new CommonResult<>(errorCode.getCode(), errorCode.getMessage(), null);
    }

    public static <T> CommonResult<T> fail(ResultCode errorCode, String message) {
        return new CommonResult<>(errorCode.getCode(), message, null);
    }

    public static <T> CommonResult<T> fail(long code, String message) {
        return new CommonResult<>(code, message, null);
    }


    public static <T> CommonResult<T> fail(String message) {
        return new CommonResult<>(ResultCode.FAILURE.getCode(), message, null);
    }
    
    public CommonResult<T> withMessage(String message) {
        this.message = message;
        return this;
    }

    public CommonResult<T> withCode(long code) {
        this.code = code;
        return this;
    }
}