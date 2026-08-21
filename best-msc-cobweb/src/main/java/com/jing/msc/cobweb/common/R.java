package com.jing.msc.cobweb.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应结果
 * <p>
 * 所有 Controller 方法返回类型统一为 {@code R<T>}，便于前端统一处理。
 * 响应示例：
 * <pre>
 * { "code": 200, "msg": "ok", "data": { ... } }
 * { "code": 500, "msg": "系统异常", "data": null }
 * </pre>
 *
 * @param <T> 业务数据类型
 * @author jing
 */
@Data
@Schema(title = "统一返回结果", description = "所有 Controller 方法返回类型统一为 R<T>")
public class R<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "业务状态码：200 成功，500 失败，其他值见业务定义", example = "200", allowableValues = {"200", "400", "401", "403", "404", "500"})
    private Integer code;

    @Schema(description = "提示信息：成功时为 ok，失败时为错误描述", example = "ok")
    private String msg;

    @Schema(description = "业务数据：可为任意类型（分页对象、实体、列表等）")
    private T data;

    public R() {
    }

    public R(Integer code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    // ============== 静态构造方法 ==============

    /**
     * 成功（无数据）
     */
    public static <T> R<T> ok() {
        return new R<>(CODE_SUCCESS, "ok", null);
    }

    /**
     * 成功（带数据）
     *
     * @param data 业务数据
     */
    public static <T> R<T> ok(T data) {
        return new R<>(CODE_SUCCESS, "ok", data);
    }

    /**
     * 成功（带消息和数据）
     *
     * @param msg  自定义成功消息
     * @param data 业务数据
     */
    public static <T> R<T> ok(String msg, T data) {
        return new R<>(CODE_SUCCESS, msg, data);
    }

    /**
     * 失败（默认 500 状态码）
     *
     * @param msg 错误信息
     */
    public static <T> R<T> fail(String msg) {
        return new R<>(CODE_SERVER_ERROR, msg, null);
    }

    /**
     * 失败（自定义状态码）
     *
     * @param code 业务状态码
     * @param msg  错误信息
     */
    public static <T> R<T> fail(int code, String msg) {
        return new R<>(code, msg, null);
    }

    // ============== 业务状态码常量 ==============

    /** 成功 */
    public static final int CODE_SUCCESS = 200;

    /** 业务异常 */
    public static final int CODE_BIZ_ERROR = 500;

    /** 参数错误 */
    public static final int CODE_BAD_REQUEST = 400;

    /** 未登录 / Token 失效 */
    public static final int CODE_UNAUTHORIZED = 401;

    /** 无权限 */
    public static final int CODE_FORBIDDEN = 403;

    /** 资源不存在 */
    public static final int CODE_NOT_FOUND = 404;

    /** 服务器错误 */
    public static final int CODE_SERVER_ERROR = 500;

    /**
     * 判断是否成功
     */
    public boolean isSuccess() {
        return code != null && code == CODE_SUCCESS;
    }
}
