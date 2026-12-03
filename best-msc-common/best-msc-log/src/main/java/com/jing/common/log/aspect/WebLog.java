package com.jing.common.log.aspect;

import java.lang.annotation.*;

/**
 * @author : jing
 * @projectName : best-msc
 * @packageName : com.jing.common.log.aspect
 * @date : 2023/3/31 14:56
 * @description : 接口访问日志注解
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD})
@Documented
public @interface WebLog {

    /**
     * 日志描述信息
     */
    String description() default "";

    /**
     * 是否打印请求参数
     */
    boolean logRequest() default true;

    /**
     * 是否打印响应结果
     */
    boolean logResponse() default true;

}
