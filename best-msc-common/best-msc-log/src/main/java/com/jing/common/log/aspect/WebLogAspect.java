package com.jing.common.log.aspect;

import com.jing.common.log.support.LogRequestSupport;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

/**
 * @author : jing
 * @projectName : best-msc
 * @packageName : com.jing.common.log.aspect
 * @date : 2023/3/31 14:59
 * @description : 接口访问日志切面
 */
@Aspect
@Component
public class WebLogAspect {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * 以自定义的 @WebLog 注解为切点
     */
    @Pointcut("@annotation(com.jing.common.log.aspect.WebLog)")
    public void webLog() {
    }

    /**
     * 统一环绕：采集请求信息、执行结果、耗时与异常
     */
    @Around("webLog()")
    public Object doAround(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        WebLog webLog = method.getAnnotation(WebLog.class);

        String description = webLog == null ? "" : webLog.description();
        boolean logRequest = webLog == null || webLog.logRequest();
        boolean logResponse = webLog == null || webLog.logResponse();

        String url = "";
        String httpMethod = "";
        String ip = "";
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            url = request.getRequestURL().toString();
            httpMethod = request.getMethod();
            ip = LogRequestSupport.resolveClientIp(request);
        }

        String classMethod = signature.getDeclaringTypeName() + "." + signature.getName();
        String requestArgs = logRequest ? LogRequestSupport.formatArgs(joinPoint.getArgs()) : "[skipped]";

        logger.info("""
                ====================== Start ======================
                URL            : {}
                Description    : {}
                HTTP Method    : {}
                Class Method   : {}
                IP             : {}
                Request Args   : {}
                """, url, description, httpMethod, classMethod, ip, requestArgs);

        Object result = null;
        Throwable error = null;
        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable ex) {
            error = ex;
            throw ex;
        } finally {
            long cost = System.currentTimeMillis() - startTime;
            if (error != null) {
                logger.error("""
                        Status         : FAIL
                        Error          : {}
                        Time-Consuming : {} ms
                        ====================== End ========================
                        """, LogRequestSupport.truncate(error.getMessage()), cost);
            } else {
                String responseArgs = logResponse
                        ? LogRequestSupport.truncate(LogRequestSupport.stringify(result))
                        : "[skipped]";
                logger.info("""
                        Status         : SUCCESS
                        Response Args  : {}
                        Time-Consuming : {} ms
                        ====================== End ========================
                        """, responseArgs, cost);
            }
        }
    }

}
