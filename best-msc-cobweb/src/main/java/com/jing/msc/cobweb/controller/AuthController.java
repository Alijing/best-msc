package com.jing.msc.cobweb.controller;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.jing.common.core.base.R;
import com.jing.common.log.aspect.WebLog;
import com.jing.common.log.oper.annotation.OperLog;
import com.jing.common.log.oper.annotation.OperType;
import com.jing.msc.cobweb.common.UserContext;
import com.jing.msc.cobweb.dto.LoginRequest;
import com.jing.msc.cobweb.service.AuthService;
import com.jing.msc.cobweb.service.TokenService;
import com.jing.msc.cobweb.util.TokenMask;
import com.jing.msc.cobweb.vo.LoginResponse;
import com.jing.msc.cobweb.vo.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * 认证 Controller
 * <p>
 * 接口设计：
 * <ul>
 *   <li>POST /login       用户登录</li>
 *   <li>POST /logout       用户退出</li>
 *   <li>POST /auth/refresh 主动刷新登录态</li>
 * </ul>
 * <p>
 * 登录/退出的安全审计由 {@link AuthService} 内 {@code AuthAuditService} 单独落库，不使用 {@code @OperLog}。
 *
 * @author jing
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@Tag(name = "认证接口", description = "用户登录、退出、刷新接口")
public class AuthController {

    private final AuthService authService;
    private final TokenService tokenService;

    @Value("${admin.token.header:Authorization}")
    private String authHeader;

    /**
     * 用户登录
     */
    @WebLog(description = "用户登录", logRequest = false, logResponse = false)
    @Operation(summary = "用户登录", description = "根据用户名密码登录，登录成功返回 token、用户信息、角色、权限和菜单树")
    @ApiOperationSupport(order = 1)
    @PostMapping("/login")
    public R<LoginResponse> login(@RequestBody @Valid LoginRequest dto, HttpServletRequest request) {
        String clientIp = resolveClientIp(request);
        log.info("[AUTH-CTRL] ▶ 登录入口 username={}, ip={}", dto.account(), clientIp);
        LoginResponse vo = authService.login(dto, clientIp);
        log.info("[AUTH-CTRL] ✔ 登录返回 token={}, userId={}, roles={}, perms={}个, menus={}个",
                TokenMask.mask(vo.getToken()), vo.getUserId(),
                vo.getRoles() == null ? 0 : vo.getRoles().size(),
                vo.getPerms() == null ? 0 : vo.getPerms().size(),
                vo.getMenus() == null ? 0 : countTree(vo.getMenus()));
        return R.ok(vo);
    }

    /**
     * 用户退出
     */
    @WebLog(description = "用户退出", logRequest = false)
    @Operation(summary = "用户退出", description = "使当前 token 失效并清除登录态")
    @ApiOperationSupport(order = 2)
    @PostMapping("/logout")
    public R logout(HttpServletRequest request) {
        String token = extractToken(request);
        String clientIp = resolveClientIp(request);
        log.info("[AUTH-CTRL] ▶ 退出入口 token={}", token == null ? "<空>" : TokenMask.mask(token));
        authService.logout(token, clientIp);
        log.info("[AUTH-CTRL] ✔ 退出完成");
        return R.ok();
    }

    /**
     * 主动刷新当前登录态
     * <p>
     * 该接口需要鉴权（路径不排除），调用方必须携带有效 token。
     */
    @WebLog(description = "刷新登录态", logResponse = false)
    @OperLog(module = "认证", title = "刷新登录态", type = OperType.QUERY, saveResponse = false)
    @Operation(summary = "刷新登录态", description = "拉取当前用户的最新 roles / perms / menus / userInfo，token 不变")
    @ApiOperationSupport(order = 3)
    @GetMapping("/auth/refresh")
    public R<LoginResponse> refresh() {
        LoginUser current = UserContext.requireLogin();
        log.info("[AUTH-CTRL] ▶ 刷新入口 userId={}, username={}",
                current.getUserId(), current.getUsername());
        // 暂时返回当前用户信息
        LoginResponse vo = new LoginResponse();
        vo.setUserId(current.getUserId());
        vo.setUsername(current.getUsername());
        vo.setNickname(current.getNickname());
        vo.setAvatar(current.getAvatar());
        vo.setRoles(current.getRoles());
        vo.setPerms(current.getPerms());
        vo.setMenus(authService.loadMenuTree(current));
        log.info("[AUTH-CTRL] ✔ 刷新返回 userId={}, roles={}, perms={}个",
                vo.getUserId(),
                vo.getRoles() == null ? 0 : vo.getRoles().size(),
                vo.getPerms() == null ? 0 : vo.getPerms().size());
        return R.ok(vo);
    }

    /**
     * 解析 Token
     */
    private String extractToken(HttpServletRequest request) {
        String token = request.getHeader(authHeader);
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return token;
    }

    /**
     * 解析客户端 IP
     */
    private String resolveClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (isInvalidIp(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (isInvalidIp(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (isInvalidIp(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    private boolean isInvalidIp(String ip) {
        return ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip);
    }

    private int countTree(Object roots) {
        if (roots == null) {
            return 0;
        }
        return 0;
    }
}
