package com.jing.common.log.support;

import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.InputStreamSource;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * 请求日志公共工具
 */
public final class LogRequestSupport {

    /** 日志内容最大长度 */
    public static final int MAX_CONTENT_LENGTH = 2000;

    /** 未知 IP */
    private static final String UNKNOWN = "unknown";

    private LogRequestSupport() {
    }

    /**
     * 解析客户端真实 IP，兼容反向代理
     */
    public static String resolveClientIp(HttpServletRequest request) {
        String[] headers = {
                "X-Forwarded-For",
                "X-Real-IP",
                "Proxy-Client-IP",
                "WL-Proxy-Client-IP",
                "HTTP_CLIENT_IP",
                "HTTP_X_FORWARDED_FOR"
        };
        for (String header : headers) {
            String ip = request.getHeader(header);
            if (ip != null && !ip.isBlank() && !UNKNOWN.equalsIgnoreCase(ip)) {
                int index = ip.indexOf(',');
                return index > 0 ? ip.substring(0, index).trim() : ip.trim();
            }
        }
        return request.getRemoteAddr();
    }

    /**
     * 格式化入参，过滤不可序列化/大对象
     */
    public static String formatArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }
        List<Object> printable = new ArrayList<>(args.length);
        for (Object arg : args) {
            if (shouldSkipArg(arg)) {
                printable.add(arg.getClass().getSimpleName());
                continue;
            }
            printable.add(truncate(stringify(arg)));
        }
        return printable.toString();
    }

    /**
     * 跳过 Request/Response/文件流等不适合直接落库/打印的参数
     */
    public static boolean shouldSkipArg(Object arg) {
        if (arg == null) {
            return false;
        }
        return arg instanceof ServletRequest
                || arg instanceof ServletResponse
                || arg instanceof MultipartFile
                || arg instanceof MultipartFile[]
                || arg instanceof InputStreamSource
                || arg instanceof InputStream
                || arg instanceof OutputStream;
    }

    /**
     * 对象转字符串
     */
    public static String stringify(Object value) {
        return value == null ? "null" : String.valueOf(value);
    }

    /**
     * 截断过长内容
     */
    public static String truncate(String content) {
        if (content == null) {
            return null;
        }
        if (content.length() <= MAX_CONTENT_LENGTH) {
            return content;
        }
        return content.substring(0, MAX_CONTENT_LENGTH) + "...(truncated)";
    }

}
