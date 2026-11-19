package com.jing.msc.cobweb.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.jing.msc.cobweb.entity.sys.Role;
import com.jing.msc.cobweb.entity.sys.Spider;
import com.jing.msc.cobweb.mapper.sys.SpiderMapper;
import com.jing.msc.cobweb.service.LoginUserRebuilder;
import com.jing.msc.cobweb.vo.LoginUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 从 DB 重建登录态（不依赖 TokenService，避免循环依赖）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LoginUserRebuilderImpl implements LoginUserRebuilder {

    private final SpiderMapper spiderMapper;

    @Override
    public LoginUser rebuildLoginUser(Long userId) {
        if (userId == null) {
            return null;
        }
        Spider spider = spiderMapper.selectOne(
                Wrappers.<Spider>lambdaQuery()
                        .eq(Spider::getId, userId)
                        .select(Spider::getId, Spider::getAccount, Spider::getName,
                                Spider::getAvatar, Spider::getStatus)
        );
        if (spider == null) {
            log.info("[AUTH-DB-REBUILD] ✗ 用户不存在 userId={}", userId);
            return null;
        }
        if (spider.getStatus() != null && spider.getStatus() == 0) {
            log.info("[AUTH-DB-REBUILD] ✗ 账号已禁用 userId={}", userId);
            return null;
        }
        LoginUser loginUser = buildLoginUser(spider);
        log.info("[AUTH-DB-REBUILD] ✓ 重建 LoginUser userId={}, roles={}",
                userId, loginUser.getRoles());
        return loginUser;
    }

    /**
     * 已持有用户实体时装配 LoginUser（登录成功路径复用）
     */
    public LoginUser buildLoginUser(Spider spider) {
        long t0 = System.currentTimeMillis();
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(spider.getId());
        loginUser.setUsername(spider.getAccount());
        loginUser.setNickname(spider.getName());
        loginUser.setAvatar(spider.getAvatar());
        loginUser.setLoginTime(System.currentTimeMillis());

        Long userId = spider.getId();
        List<String> roleCodes = loadRoleCodesByUserId(userId);
        loginUser.setRoles(roleCodes);
        log.info("[AUTH-LOGIN] · 查询角色 userId={}, roleCodes={}, 耗时={}ms",
                userId, roleCodes, System.currentTimeMillis() - t0);

        List<String> perms = loadPermsByUserId(userId);
        loginUser.setPerms(perms);
        log.info("[AUTH-LOGIN] · 查询权限标识 userId={}, perms.size={}, 耗时={}ms",
                userId, perms.size(), System.currentTimeMillis() - t0);

        return loginUser;
    }

    private List<String> loadRoleCodesByUserId(Long userId) {
        if (userId == null) {
            return new ArrayList<>();
        }
        List<Role> roles = spiderMapper.selectRoleByUserId(userId);
        if (roles == null || roles.isEmpty()) {
            return new ArrayList<>();
        }
        return roles.stream()
                .map(Role::getCode)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private List<String> loadPermsByUserId(Long userId) {
        if (userId == null) {
            return new ArrayList<>();
        }
        List<String> perms = spiderMapper.selectPermsByUserId(userId);
        if (perms == null) {
            return new ArrayList<>();
        }
        return perms.stream().distinct().sorted().collect(Collectors.toList());
    }
}
