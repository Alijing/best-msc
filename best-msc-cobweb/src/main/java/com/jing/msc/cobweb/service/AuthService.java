package com.jing.msc.cobweb.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.jing.msc.cobweb.common.BizException;
import com.jing.msc.cobweb.entity.dto.LoginRequest;
import com.jing.msc.cobweb.entity.sys.Role;
import com.jing.msc.cobweb.entity.sys.Spider;
import com.jing.msc.cobweb.entity.sys.vo.MenuNode;
import com.jing.msc.cobweb.entity.vo.LoginResponse;
import com.jing.msc.cobweb.entity.vo.LoginUser;
import com.jing.msc.cobweb.enums.sys.I18nEnum;
import com.jing.msc.cobweb.mapper.sys.SpiderMapper;
import com.jing.msc.cobweb.service.sys.MenuService;
import com.jing.msc.cobweb.util.PasswordUtil;
import com.jing.msc.cobweb.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 认证服务
 * <p>
 * 实现登录、退出、登录态查询等核心能力。
 * <p>
 * 登录流程：
 * <ol>
 *   <li>校验账号存在性、状态、锁定</li>
 *   <li>BCrypt 校验密码</li>
 *   <li>加载角色编码</li>
 *   <li>加载权限标识（按钮 perms，去重）</li>
 *   <li>加载可见菜单树</li>
 *   <li>装配 LoginUser → TokenService.createToken → 组装 LoginResponse</li>
 *   <li>更新 last_login_time / last_login_ip</li>
 * </ol>
 *
 * @author jing
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    /** 账号被锁定时错误信息 */
    private static final String MSG_LOCKED = "账号已被锁定，请稍后再试";
    /** 账号被禁用时错误信息 */
    private static final String MSG_DISABLED = "账号已被禁用";
    /** 用户不存在 */
    private static final String MSG_USER_NOT_FOUND = "用户不存在";
    /** 密码错误 */
    private static final String MSG_BAD_CREDENTIALS = "用户名或密码错误";

    /** 密码连续错误次数 Redis key */
    private static final String FAIL_COUNT_KEY_PREFIX = "user:login:fail:";

    /** 密码连续错误次数达到该值后锁定账号 */
    @Value("${admin.auth.max-fail-count:5}")
    private int maxFailCount;

    /** 账号锁定时长（分钟） */
    @Value("${admin.auth.lock-duration-minutes:30}")
    private long lockDurationMinutes;

    /** Token 有效期（秒） */
    @Value("${admin.token.expire:7200}")
    private long tokenExpire;

    private final SpiderMapper spiderMapper;
    private final TokenService tokenService;
    private final MenuService menuService;

    // ============== 登录 ==============

    /**
     * 用户登录
     *
     * @param dto      登录请求
     * @param clientIp 客户端 IP
     * @return 登录响应
     */
    @Transactional(rollbackFor = Exception.class)
    public LoginResponse login(LoginRequest dto, String clientIp) {
        long t0 = System.currentTimeMillis();
        log.info("[AUTH-LOGIN] ▶ 收到登录请求 username={}, ip={}", dto.getAccount(), clientIp);

        // 1) 查用户
        Spider spider = spiderMapper.selectOne(
                Wrappers.<Spider>lambdaQuery()
                        .eq(Spider::getAccount, dto.getAccount())
        );
        if (spider == null) {
            log.info("[AUTH-LOGIN] ✗ 用户不存在 username={}, 耗时={}ms", dto.getAccount(), System.currentTimeMillis() - t0);
            throw new BizException(MSG_BAD_CREDENTIALS);
        }
        log.info("[AUTH-LOGIN] ✓ 命中用户 userId={}, nickname={}, status={}",
                spider.getId(), spider.getName(), spider.getStatus());

        // 2) 状态校验（status=1 正常，status=0 禁用）
        if (spider.getStatus() != null && spider.getStatus() == 0) {
            log.info("[AUTH-LOGIN] ✗ 账号已禁用 userId={}, 耗时={}ms", spider.getId(), System.currentTimeMillis() - t0);
            throw new BizException(BizException.CODE_FORBIDDEN, MSG_DISABLED);
        }

        // 3) 锁定校验
        if (spider.getPwdLockUntil() != null && spider.getPwdLockUntil().isAfter(LocalDateTime.now())) {
            log.info("[AUTH-LOGIN] ✗ 账号被锁定 userId={}, 解锁时间={}, 耗时={}ms",
                    spider.getId(), spider.getPwdLockUntil(), System.currentTimeMillis() - t0);
            throw new BizException(BizException.CODE_FORBIDDEN, MSG_LOCKED);
        }

        // 4) 密码校验（密码错误时累计失败次数，达到阈值自动锁定）
        if (!PasswordUtil.matches(dto.getPassword(), spider.getPassword())) {
            log.info("[AUTH-LOGIN] ✗ 密码错误 userId={}, 耗时={}ms", spider.getId(), System.currentTimeMillis() - t0);
            onPasswordFail(spider.getId());
            throw new BizException(MSG_BAD_CREDENTIALS);
        }
        log.info("[AUTH-LOGIN] ✓ 密码校验通过 userId={}", spider.getId());
        onPasswordSuccess(spider.getId());

        // 5) 加载角色 / 权限 / 菜单
        LoginUser loginUser = buildLoginUser(spider);
        log.info("[AUTH-LOGIN] ✓ 加载登录态 roles={}, perms={}",
                loginUser.getRoles(), loginUser.getPerms());

        // 6) 签发 token 并写入 Redis
        String token = tokenService.createToken(loginUser);
        log.info("[AUTH-LOGIN] ✓ 签发 token token={}, userId={}", token, spider.getId());

        // 7) 异步更新最后登录信息
        updateLastLoginAsync(spider.getId(), clientIp);

        // 8) 装配 LoginResponse
        LoginResponse vo = buildLoginVO(loginUser, token);
        log.info("[AUTH-LOGIN] ✔ 登录成功 userId={}, username={}, roles={}, perms={}个, menus={}个, 总耗时={}ms",
                vo.getUserId(), vo.getUsername(),
                vo.getRoles() == null ? 0 : vo.getRoles().size(),
                vo.getPerms() == null ? 0 : vo.getPerms().size(),
                vo.getMenus() == null ? 0 : countTree(vo.getMenus()),
                System.currentTimeMillis() - t0);
        return vo;
    }

    // ============== 退出 ==============

    /**
     * 退出登录
     */
    public void logout(String token) {
        tokenService.logout(token);
        log.info("用户退出：token={}", token);
    }

    // ============== DB 重建登录态（权限实时生效） ==============

    /**
     * 从 DB 重建 LoginUser 并回写 Redis
     */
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
        // 回写 user:auth:userId（由 TokenService 在 Lua 中处理）
        log.info("[AUTH-DB-REBUILD] ✓ 重建 LoginUser userId={}, roles={}",
                userId, loginUser.getRoles());
        return loginUser;
    }

    // ============== 内部：构建登录态 ==============

    /**
     * 加载用户角色、权限并装配 LoginUser
     */
    private LoginUser buildLoginUser(Spider spider) {
        long t0 = System.currentTimeMillis();
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(spider.getId());
        loginUser.setUsername(spider.getAccount());
        loginUser.setNickname(spider.getName());
        loginUser.setAvatar(spider.getAvatar());
        loginUser.setLoginTime(System.currentTimeMillis());

        Long userId = spider.getId();

        // 角色编码
        List<String> roleCodes = loadRoleCodesByUserId(userId);
        loginUser.setRoles(roleCodes);
        log.info("[AUTH-LOGIN] · 查询角色 userId={}, roleCodes={}, 耗时={}ms",
                userId, roleCodes, System.currentTimeMillis() - t0);

        // 权限标识
        List<String> perms = loadPermsByUserId(userId);
        loginUser.setPerms(perms);
        log.info("[AUTH-LOGIN] · 查询权限标识 userId={}, perms.size={}, 耗时={}ms",
                userId, perms.size(), System.currentTimeMillis() - t0);

        return loginUser;
    }

    /**
     * 装配 LoginResponse
     */
    private LoginResponse buildLoginVO(LoginUser loginUser, String token) {
        LoginResponse vo = new LoginResponse();
        vo.setToken(token);
        vo.setUserId(loginUser.getUserId());
        vo.setUsername(loginUser.getUsername());
        vo.setNickname(loginUser.getNickname());
        vo.setAvatar(loginUser.getAvatar());
        vo.setRoles(loginUser.getRoles());
        vo.setPerms(loginUser.getPerms());

        // 加载菜单树
        List<MenuNode> menus = loadMenuTree(loginUser);
        vo.setMenus(menus);
        return vo;
    }

    /**
     * 查询用户的角色编码列表
     */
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

    /**
     * 查询用户权限标识
     */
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

    /**
     * 加载菜单树
     */
    private List<MenuNode> loadMenuTree(LoginUser loginUser) {
        if (loginUser.getUserId() == null) {
            return new ArrayList<>();
        }
        // 加载用户菜单
        List<MenuNode> menuNodes = spiderMapper.selectMenuByUserId(loginUser.getUserId(), I18nEnum.zh_CN.getValue());
        if (menuNodes == null || menuNodes.isEmpty()) {
            return new ArrayList<>();
        }
        // 构建菜单树
        return menuService.buildMenuTree(menuNodes, 0L);
    }

    /**
     * 更新最后登录时间 / IP（best-effort）
     */
    private void updateLastLoginAsync(Long userId, String clientIp) {
        if (userId == null) {
            return;
        }
        try {
            Spider update = new Spider();
            update.setId(userId);
            update.setLastLoginTime(LocalDateTime.now());
            update.setLastLoginIp(clientIp);
            spiderMapper.updateById(update);
            log.info("[AUTH-LOGIN] · 更新最后登录信息 userId={}, ip={}", userId, clientIp);
        } catch (Exception e) {
            log.warn("[AUTH-LOGIN] · 更新最后登录信息失败，userId={}", userId, e);
        }
    }

    // ============== 密码失败次数与账号锁定 ==============

    /**
     * 密码错误：累计失败次数，达到阈值后写库锁定账号
     * <p>
     * 失败计数走 Redis（key: {@code user:login:fail:{userId}}），TTL 与锁定时长一致。
     * 达到 {@link #maxFailCount} 时清空计数并把 {@code pwd_lock_until} 写入 DB。
     */
    private void onPasswordFail(Long userId) {
        if (userId == null) {
            return;
        }
        try {
            String key = FAIL_COUNT_KEY_PREFIX + userId;
            Long count = RedisUtil.incr(key);
            if (count != null && count == 1L) {
                // 第一次失败：设置过期时间
                RedisUtil.expire(key, lockDurationMinutes * 60L);
            }
            log.info("[AUTH-LOCK] · 密码失败 userId={}, failCount={}/{}, lockMinutes={}",
                    userId, count, maxFailCount, lockDurationMinutes);

            if (count != null && count >= maxFailCount) {
                // 达到阈值：写库锁定 + 清空 Redis 计数
                Spider update = new Spider();
                update.setId(userId);
                update.setPwdLockUntil(LocalDateTime.now().plusMinutes(lockDurationMinutes));
                spiderMapper.updateById(update);
                try {
                    RedisUtil.del(key);
                } catch (Exception ignored) {
                    // 清理失败不影响主流程
                }
                log.warn("[AUTH-LOCK] ⚠ 账号已自动锁定 userId={}, failCount={}, 锁定时长={}分钟",
                        userId, count, lockDurationMinutes);
            }
        } catch (Exception e) {
            log.warn("[AUTH-LOCK] · 记录失败次数异常，userId={}", userId, e);
        }
    }

    /**
     * 密码成功：清空失败计数（best-effort）
     */
    private void onPasswordSuccess(Long userId) {
        if (userId == null) {
            return;
        }
        try {
            String key = FAIL_COUNT_KEY_PREFIX + userId;
            RedisUtil.del(key);
            log.info("[AUTH-LOCK] · 密码成功 userId={}, 清空失败计数", userId);
        } catch (Exception e) {
            log.warn("[AUTH-LOCK] · 清空失败次数异常 userId={}", userId, e);
        }
    }

    // ============== 工具方法 ==============

    /**
     * 统计菜单树节点总数
     */
    private int countTree(List<MenuNode> roots) {
        if (roots == null || roots.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (MenuNode vo : roots) {
            count++;
            if (vo.getChildren() != null) {
                count += countTree(vo.getChildren());
            }
        }
        return count;
    }
}
