package com.jing.msc.cobweb.config;

import com.jing.msc.cobweb.interceptor.AuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置
 * <p>
 * 负责：
 * <ul>
 *   <li>注册 {@link AuthInterceptor} 鉴权拦截器</li>
 *   <li>配置 CORS 跨域</li>
 * </ul>
 *
 * @author jing
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    /**
     * 允许的 Origin 模式，多个用逗号分隔。
     * 默认 *；生产请通过 CORS_ORIGINS / admin.cors.allowed-origin-patterns 配置具体域名。
     */
    @Value("${admin.cors.allowed-origin-patterns:*}")
    private String allowedOriginPatterns;

    /**
     * 注册拦截器
     * <p>
     * 拦截范围：所有路径
     * 排除：登录、注册、健康检查、测试端点、接口文档
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        // 登录相关
                        "/login",
                        "/logout",
                        "/register",
                        // 健康检查
                        "/health",
                        // 测试端点（开发期）
                        "/test/**",
                        // Knife4j 接口文档
                        "/doc.html",
                        "/v3/api-docs/**",
                        "/swagger-resources/**",
                        "/webjars/**",
                        "/favicon.ico",
                        // WebSocket
                        "/ws/**"
                );
    }

    /**
     * 跨域配置（白名单来自 admin.cors.allowed-origin-patterns）
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        String[] origins = StringUtils.tokenizeToStringArray(allowedOriginPatterns, ",");
        if (origins.length == 0) {
            origins = new String[]{"*"};
        }
        registry.addMapping("/**")
                .allowedOriginPatterns(origins)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
