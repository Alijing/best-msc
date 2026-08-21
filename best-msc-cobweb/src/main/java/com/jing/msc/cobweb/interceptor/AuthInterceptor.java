package com.jing.msc.cobweb.interceptor;

import com.jing.msc.cobweb.common.UserContext;
import com.jing.msc.cobweb.entity.vo.LoginUser;
import com.jing.msc.cobweb.service.TokenService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 鉴权拦截器
 * <p>
 * 流程：
 * <ol>
 *   <li>从请求头读取 token</li>
 *   <li>调用 {@link TokenService#verify(String)} 校验 token</li>
 *   <li>将登录态写入 {@link UserContext}（ThreadLocal）</li>
 *   <li>请求结束后在 afterCompletion 中清除（避免线程池污染）</li>
 * </ol>
 *
 * @author jing
 */
@Slf4j
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final TokenService tokenService;

    @Value("${admin.token.header:Authorization}")
    private String header;

    public AuthInterceptor(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    /**
     * 请求处理前：校验 token，注入登录态
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // OPTIONS 跨域预检直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader(header);
        String uri = request.getRequestURI();
        log.info("[AUTH-INT] ▶ 拦截 uri={}, method={}, hasToken={}",
                uri, request.getMethod(), token != null && !token.isEmpty());

        LoginUser loginUser = tokenService.verify(token);
        UserContext.set(loginUser);
        log.info("[AUTH-INT] ✔ 鉴权通过 uri={}, userId={}, username={}",
                uri, loginUser.getUserId(), loginUser.getUsername());
        return true;
    }

    /**
     * 请求结束后：清除 ThreadLocal
     * <p>
     * 必须调用！否则线程被线程池复用时，会把上一个请求的登录态带到下一个请求中。
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }
}
