package com.jing.msc.cobweb.config;

import com.jing.msc.cobweb.interceptor.AuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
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
     * 跨域配置
     * <p>
     * 生产环境请将 allowedOriginPatterns 改为具体的前端域名。
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
