package com.jing.msc.cobweb.controller;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.jing.common.core.base.R;
import com.jing.common.log.aspect.WebLog;
import com.jing.common.log.oper.annotation.OperLog;
import com.jing.common.log.oper.annotation.OperType;
import com.jing.msc.cobweb.common.UserContext;
import com.jing.msc.cobweb.vo.LoginUser;
import com.jing.msc.cobweb.service.TokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理员鉴权操作
 * <p>
 * 暴露管理员对登录态的强制管理能力（踢人下线等）。
 *
 * @author jing
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin")
@Tag(name = "管理员鉴权", description = "管理员对登录态的强制管理能力（踢人下线等）")
public class AdminAuthController {

    private final TokenService tokenService;

    /**
     * 踢人下线（强制登出）
     * <p>
     * 场景：管理员在后台对某用户执行"封号/冻结"操作时调用，
     * 让该用户的所有在线会话立即失效。
     *
     * @param targetUserId 被踢用户的 userId
     * @return 操作结果
     */
    @WebLog(description = "踢人下线")
    @OperLog(module = "管理员鉴权", title = "踢人下线", type = OperType.OTHER)
    @Operation(summary = "踢人下线（强制登出）", description = "管理员让指定用户的所有在线会话立即失效；不能踢出自己")
    @ApiOperationSupport(order = 1)
    @PostMapping("/users/{userId}/kickOut")
    public R kickOut(
            @Parameter(description = "被踢用户的 userId", required = true, example = "1001")
            @PathVariable("userId") Long targetUserId) {
        LoginUser operator = UserContext.get();
        if (operator == null) {
            return R.fail(401, "未登录");
        }
        if (targetUserId == null) {
            return R.fail(400, "userId 不能为空");
        }
        // 安全：禁止自己踢自己
        if (targetUserId.equals(operator.getUserId())) {
            log.warn("[ADMIN-KICK] ✗ 操作员不能踢自己 operatorUserId={}, targetUserId={}",
                    operator.getUserId(), targetUserId);
            return R.fail(400, "不能踢出自己");
        }

        log.info("[ADMIN-KICK] ▶ 收到踢人请求 operatorUserId={}, targetUserId={}",
                operator.getUserId(), targetUserId);
        tokenService.kickOut(targetUserId);
        log.info("[ADMIN-KICK] ✓ 踢人成功 targetUserId={}", targetUserId);
        return R.ok();
    }
}
