package com.yishan.canteen.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应体：所有接口均返回该结构，便于前端统一处理
 */
@Data
public class Result<T> implements Serializable {

    //业务状态码，200表示成功
    private int code;
    //提示信息
    private String message;
    // 业务数据
    private T data;

    public Result() {
    }

    public Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> Result<T> ok() {
        return new Result<>(ResultCode.SUCCESS, "操作成功", null);
    }

    public static <T> Result<T> ok(T data) {
        return new Result<>(ResultCode.SUCCESS, "操作成功", data);
    }

    public static <T> Result<T> ok(String message, T data) {
        return new Result<>(ResultCode.SUCCESS, message, data);
    }

    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null);
    }

    public static <T> Result<T> fail(String message) {
        return new Result<>(ResultCode.BAD_REQUEST, message, null);
    }
}
