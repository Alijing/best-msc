package com.jing.common.core.base;

import com.jing.common.core.enums.ResultEnum;

import java.io.Serializable;

/**
 * @author : jing
 * @projectName : best-msc
 * @date : 2026/8/21
 * @description : 通用API响应基类（用于内部服务调用）
 */
public class ApiResponse<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    private Boolean success;

    private Integer code;

    private String message;

    private T data;

    ApiResponse() {
    }

    /**
     * 返回成功（无数据）
     */
    public static <T> ApiResponse<T> ok() {
        ApiResponse<T> br = new ApiResponse<>();
        br.setSuccess(ResultEnum.SUCCESS.getSuccess());
        br.setCode(ResultEnum.SUCCESS.getCode());
        br.setMessage(ResultEnum.SUCCESS.getMessage());
        return br;
    }

    /**
     * 返回成功（带数据）
     */
    public static <T> ApiResponse<T> ok(T data) {
        ApiResponse<T> br = new ApiResponse<>();
        br.setSuccess(ResultEnum.SUCCESS.getSuccess());
        br.setCode(ResultEnum.SUCCESS.getCode());
        br.setMessage(ResultEnum.SUCCESS.getMessage());
        br.setData(data);
        return br;
    }

    /**
     * 返回成功（带消息和数据）
     */
    public static <T> ApiResponse<T> ok(T data, String message) {
        ApiResponse<T> br = new ApiResponse<>();
        br.setSuccess(ResultEnum.SUCCESS.getSuccess());
        br.setCode(ResultEnum.SUCCESS.getCode());
        br.setMessage(message);
        br.setData(data);
        return br;
    }

    /**
     * 返回失败（默认错误）
     */
    public static <T> ApiResponse<T> error() {
        ApiResponse<T> br = new ApiResponse<>();
        br.setSuccess(ResultEnum.UNKNOWN_ERROR.getSuccess());
        br.setCode(ResultEnum.UNKNOWN_ERROR.getCode());
        br.setMessage(ResultEnum.UNKNOWN_ERROR.getMessage());
        return br;
    }

    /**
     * 返回失败（带错误消息）
     */
    public static <T> ApiResponse<T> error(String message) {
        ApiResponse<T> br = new ApiResponse<>();
        br.setSuccess(ResultEnum.UNKNOWN_ERROR.getSuccess());
        br.setCode(ResultEnum.UNKNOWN_ERROR.getCode());
        br.setMessage(message);
        return br;
    }

    /**
     * 返回失败（带错误码和消息）
     */
    public static <T> ApiResponse<T> error(Integer code, String message) {
        ApiResponse<T> br = new ApiResponse<>();
        br.setSuccess(ResultEnum.UNKNOWN_ERROR.getSuccess());
        br.setCode(code);
        br.setMessage(message);
        return br;
    }

    /**
     * 返回失败（从枚举获取错误信息）
     */
    public static <T> ApiResponse<T> error(ResultEnum resultEnum) {
        ApiResponse<T> br = new ApiResponse<>();
        br.setSuccess(false);
        br.setCode(resultEnum.getCode());
        br.setMessage(resultEnum.getMessage());
        return br;
    }

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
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
}
