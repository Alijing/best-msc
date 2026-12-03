package com.jing.common.log.oper.aspect;

import com.jing.common.log.oper.annotation.OperLog;
import com.jing.common.log.oper.event.OperLogEvent;
import com.jing.common.log.oper.model.OperLogRecord;
import com.jing.common.log.oper.spi.OperLogUserProvider;
import com.jing.common.log.support.LogRequestSupport;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.annotation.Order;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 操作日志切面：采集后异步持久化
 */
@Aspect
@Order(100)
public class OperLogAspect {

    /** 成功 */
    private static final int STATUS_SUCCESS = 0;

    /** 失败 */
    private static final int STATUS_FAIL = 1;

    private final ApplicationEventPublisher eventPublisher;

    private final OperLogUserProvider userProvider;

    public OperLogAspect(ApplicationEventPublisher eventPublisher, OperLogUserProvider userProvider) {
        this.eventPublisher = eventPublisher;
        this.userProvider = userProvider;
    }

    /**
     * 环绕采集操作日志
     */
    @Around("@annotation(operLog)")
    public Object doAround(ProceedingJoinPoint joinPoint, OperLog operLog) throws Throwable {
        long startTime = System.currentTimeMillis();
        OperLogRecord.Builder builder = buildBaseRecord(joinPoint, operLog);
        Object result;
        try {
            result = joinPoint.proceed();
            builder.status(STATUS_SUCCESS);
            if (operLog.saveResponse()) {
                builder.jsonResult(LogRequestSupport.truncate(LogRequestSupport.stringify(result)));
            }
            return result;
        } catch (Throwable ex) {
            builder.status(STATUS_FAIL);
            builder.errorMsg(LogRequestSupport.truncate(ex.getMessage()));
            throw ex;
        } finally {
            // 业务执行后再取操作人：登录成功写入上下文后也能记到真实用户；失败请求同样可审计
            fillOperator(builder);
            builder.costTime(System.currentTimeMillis() - startTime);
            builder.operTime(LocalDateTime.now());
            eventPublisher.publishEvent(new OperLogEvent(this, builder.build()));
        }
    }

    /**
     * 组装基础操作日志构建器（不含操作人，操作人在 finally 中统一填充）
     */
    private OperLogRecord.Builder buildBaseRecord(ProceedingJoinPoint joinPoint, OperLog operLog) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        OperLogRecord.Builder builder = OperLogRecord.builder()
                .module(operLog.module())
                .title(operLog.title())
                .businessType(operLog.type().getCode())
                .method(method.getDeclaringClass().getName() + "." + method.getName());

        if (operLog.saveRequest()) {
            builder.requestParam(LogRequestSupport.formatArgs(joinPoint.getArgs()));
        }

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            builder.requestMethod(request.getMethod())
                    .operUrl(request.getRequestURI())
                    .operIp(LogRequestSupport.resolveClientIp(request));
        }
        return builder;
    }

    /**
     * 填充操作人信息
     */
    private void fillOperator(OperLogRecord.Builder builder) {
        builder.operName(userProvider.getUsername())
                .userId(userProvider.getUserId());
    }

}
