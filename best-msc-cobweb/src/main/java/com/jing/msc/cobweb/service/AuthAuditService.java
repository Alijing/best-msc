package com.jing.msc.cobweb.service;

import com.jing.common.log.oper.annotation.OperType;
import com.jing.common.log.oper.model.OperLogRecord;
import com.jing.common.log.oper.recorder.OperLogRecorder;
import com.jing.msc.cobweb.vo.LoginResponse;
import com.jing.msc.cobweb.vo.LoginUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 认证安全审计：登录/退出单独落库，不走 {@code @OperLog} 切面
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthAuditService {

    private static final int STATUS_SUCCESS = 0;

    private static final int STATUS_FAIL = 1;

    private final ObjectProvider<OperLogRecorder> recorderProvider;

    /**
     * 记录登录成功
     */
    public void loginSuccess(LoginResponse vo, String clientIp, long costMs) {
        OperLogRecord record = OperLogRecord.builder()
                .module("认证")
                .title("用户登录")
                .businessType(OperType.OTHER.getCode())
                .method("com.jing.msc.cobweb.service.AuthService.login")
                .requestMethod("POST")
                .operUrl("/login")
                .operName(vo == null ? null : vo.getUsername())
                .userId(vo == null ? null : vo.getUserId())
                .operIp(clientIp)
                .status(STATUS_SUCCESS)
                .costTime(costMs)
                .operTime(LocalDateTime.now())
                .build();
        save(record);
    }

    /**
     * 记录登录失败
     */
    public void loginFail(String account, String clientIp, String errorMsg, long costMs) {
        OperLogRecord record = OperLogRecord.builder()
                .module("认证")
                .title("用户登录")
                .businessType(OperType.OTHER.getCode())
                .method("com.jing.msc.cobweb.service.AuthService.login")
                .requestMethod("POST")
                .operUrl("/login")
                .operName(account)
                .userId(null)
                .operIp(clientIp)
                .status(STATUS_FAIL)
                .errorMsg(errorMsg)
                .costTime(costMs)
                .operTime(LocalDateTime.now())
                .build();
        save(record);
    }

    /**
     * 记录退出
     */
    public void logout(LoginUser user, String clientIp, long costMs) {
        OperLogRecord record = OperLogRecord.builder()
                .module("认证")
                .title("用户退出")
                .businessType(OperType.OTHER.getCode())
                .method("com.jing.msc.cobweb.service.AuthService.logout")
                .requestMethod("POST")
                .operUrl("/logout")
                .operName(user == null ? null : user.getUsername())
                .userId(user == null ? null : user.getUserId())
                .operIp(clientIp)
                .status(STATUS_SUCCESS)
                .costTime(costMs)
                .operTime(LocalDateTime.now())
                .build();
        save(record);
    }

    private void save(OperLogRecord record) {
        OperLogRecorder recorder = recorderProvider.getIfAvailable();
        if (recorder == null) {
            log.warn("[AUTH-AUDIT] 未找到 OperLogRecorder，跳过审计: {}", record.title());
            return;
        }
        try {
            recorder.record(record);
        } catch (Exception ex) {
            log.error("[AUTH-AUDIT] 保存失败: {}", ex.getMessage(), ex);
        }
    }

}
