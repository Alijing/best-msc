package com.jing.common.log.oper.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解（持久化）
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD})
@Documented
public @interface OperLog {

    /**
     * 业务模块
     */
    String module() default "";

    /**
     * 操作描述
     */
    String title() default "";

    /**
     * 操作类型
     */
    OperType type() default OperType.OTHER;

    /**
     * 是否保存请求参数
     */
    boolean saveRequest() default true;

    /**
     * 是否保存响应结果
     */
    boolean saveResponse() default false;

}
