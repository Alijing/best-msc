package com.jing.msc.cobweb.service;

import com.jing.common.core.base.R;
import com.jing.common.core.exception.BizException;
import com.jing.msc.cobweb.util.JsonUtil;
import com.jing.msc.cobweb.util.RedisUtil;
import com.jing.msc.cobweb.util.TokenMask;
import com.jing.msc.cobweb.vo.LoginUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Token 校验服务
 * <p>
 * 用于解析并校验请求头中的 token，返回对应的 {@link LoginUser}。
 * <p>
 * Redis Key 设计：
 * <ul>
 *   <li>{@code token:tk_xxx}      → userId，用于快速反查</li>
 *   <li>{@code user:auth:{userId}} → LoginUser JSON，用于读取完整登录态</li>
 *   <li>{@code user:token:{userId}} → token，用于单点登录踢人</li>
 * </ul>
 *
 * <h3>并发与过期处理</h3>
 * 所有 "读 + 续期"、"清理 + 写入"、"批量删除" 操作均通过 Lua 脚本执行，
 * 保证 Redis 端原子性，避免以下竞态：
 * <ul>
 *   <li>verify 中 token 与 auth 续期不一致</li>
 *   <li>createToken 中旧 token 清理与新 token 写入穿插导致单点登录失效</li>
 *   <li>logout 中 GET → DELETE 期间被并发覆盖</li>
 *   <li>verify 失败时仍被错误续期</li>
 * </ul>
 *
 * @author jing
 */
@Slf4j
@Service
public class TokenService {

    /** Redis Key 前缀 */
    private static final String PREFIX_TOKEN = "token:";
    private static final String PREFIX_AUTH = "user:auth:";
    private static final String PREFIX_UTOKEN = "user:token:";

    /** token 字符串前缀（便于从日志中快速识别） */
    private static final String TOKEN_PREFIX = "tk_";

    /**
     * 校验 + 滑动过期（Lua 原子脚本）
     * <p>
     * KEYS[1] = token:{token}
     * ARGV[1] = ttl（秒）
     * <p>
     * 返回值（三元组）：
     * <ul>
     *   <li>{nil,  nil, 0} —— token 不存在（真登录失效）</li>
     *   <li>{userId, authJson, 1} —— 校验通过且 3 个 key 已滑动续期</li>
     *   <li>{userId, nil, 2} —— token 存在但 user:auth 缺失（缓存丢失，需 DB 重建）</li>
     * </ul>
     */
    private static final String LUA_VERIFY = ""
            + "local userId = redis.call('GET', KEYS[1])\n"
            + "if not userId then return {nil, nil, 0} end\n"
            + "local authKey = 'user:auth:' .. userId\n"
            + "local authJson = redis.call('GET', authKey)\n"
            + "local ttl = tonumber(ARGV[1])\n"
            + "if authJson then\n"
            + "    redis.call('EXPIRE', KEYS[1], ttl)\n"
            + "    redis.call('EXPIRE', authKey, ttl)\n"
            + "    redis.call('EXPIRE', 'user:token:' .. userId, ttl)\n"
            + "    return {userId, authJson, 1}\n"
            + "end\n"
            + "-- token 存在但 user:auth 缺失：仅续期 token（user:auth 等回查 DB 后回写）\n"
            + "redis.call('EXPIRE', KEYS[1], ttl)\n"
            + "return {userId, nil, 2}\n";

    /**
     * 签发 token（Lua 原子脚本）：同时完成旧 token 链清理 + 新 token 链写入
     * <p>
     * ARGV[1] = newToken, ARGV[2] = userId, ARGV[3] = authJson, ARGV[4] = ttl
     * <p>
     * 返回：{ newToken, oldToken（无则 ''）, oldDeleted（'1'/'0'） }
     */
    private static final String LUA_CREATE = ""
            + "local newToken = ARGV[1]\n"
            + "local userId = ARGV[2]\n"
            + "local authJson = ARGV[3]\n"
            + "local ttl = tonumber(ARGV[4])\n"
            + "redis.call('SET', 'token:' .. newToken, userId, 'EX', ttl)\n"
            + "redis.call('SET', 'user:auth:' .. userId, authJson, 'EX', ttl)\n"
            + "local oldToken = redis.call('GET', 'user:token:' .. userId)\n"
            + "local oldDeleted = '0'\n"
            + "if oldToken and oldToken ~= '' and oldToken ~= newToken then\n"
            + "    redis.call('DEL', 'token:' .. oldToken)\n"
            + "    oldDeleted = '1'\n"
            + "end\n"
            + "redis.call('DEL', 'user:token:' .. userId)\n"
            + "redis.call('SET', 'user:token:' .. userId, newToken, 'EX', ttl)\n"
            + "return {tostring(newToken), tostring(oldToken or ''), oldDeleted}\n";

    /**
     * 退出登录（Lua 原子脚本）：根据 token 一次性清理 3 个 key
     * <p>
     * ARGV[1] = token
     * <p>
     * 返回：userId（token 无效则返回空字符串）
     */
    private static final String LUA_LOGOUT = ""
            + "local userId = redis.call('GET', 'token:' .. ARGV[1])\n"
            + "if not userId then return '' end\n"
            + "redis.call('DEL', 'token:' .. ARGV[1])\n"
            + "redis.call('DEL', 'user:auth:' .. userId)\n"
            + "redis.call('DEL', 'user:token:' .. userId)\n"
            + "return userId\n";

    /**
     * 踢人下线（Lua 原子脚本）：把"查 user:token → 删 3 个 key"合并为单步原子操作
     * <p>
     * KEYS[1] = user:token:{userId}
     * <p>
     * 返回：{ userId, token }；user/token 无效则对应位置为 ''，调用方据此判断跳过。
     */
    private static final String LUA_KICKOUT = ""
            + "local token = redis.call('GET', KEYS[1])\n"
            + "if not token or token == '' then\n"
            + "    return {'', ''}\n"
            + "end\n"
            + "local userId = redis.call('GET', 'token:' .. token)\n"
            + "if not userId then\n"
            + "    redis.call('DEL', KEYS[1])\n"
            + "    return {'', tostring(token)}\n"
            + "end\n"
            + "redis.call('DEL', 'token:' .. token)\n"
            + "redis.call('DEL', 'user:auth:' .. userId)\n"
            + "redis.call('DEL', KEYS[1])\n"
            + "return {tostring(userId), tostring(token)}\n";

    private final RedisScript<List> verifyScript;
    private final RedisScript<List> createScript;
    private final RedisScript<String> logoutScript;
    private final RedisScript<List> kickOutScript;

    /** 通过接口注入，避免与 AuthService 形成循环依赖 */
    private final LoginUserRebuilder loginUserRebuilder;
    private final RedisUtil redisUtil;

    @Value("${admin.token.expire:7200}")
    private long expire;

    public TokenService(LoginUserRebuilder loginUserRebuilder, RedisUtil redisUtil) {
        this.loginUserRebuilder = loginUserRebuilder;
        this.redisUtil = redisUtil;
        this.verifyScript = new DefaultRedisScript<>(LUA_VERIFY, List.class);
        this.createScript = new DefaultRedisScript<>(LUA_CREATE, List.class);
        this.logoutScript = new DefaultRedisScript<>(LUA_LOGOUT, String.class);
        this.kickOutScript = new DefaultRedisScript<>(LUA_KICKOUT, List.class);
    }

    // ============== 校验 ==============

    /**
     * 校验 token，返回登录态（GET + EXPIRE 通过 Lua 原子执行）
     *
     * @param token 请求头中的 token
     * @return 登录态信息
     * @throws BizException 401 - token 缺失 / 无效 / 登录已失效
     */
    public LoginUser verify(String token) {
        // 1. 校验 token 非空
        if (token == null || token.isEmpty()) {
            log.info("[AUTH-TOKEN] ✗ 校验失败 token 为空");
            throw new BizException(R.CODE_UNAUTHORIZED, "未登录");
        }
        log.info("[AUTH-TOKEN] ▶ 校验 token={}", TokenMask.mask(token));

        // 正常流程：Lua 原子执行 GET + 续期，返回三元组 {userId, authJson, status}
        List<?> result;
        try {
            result = redisUtil.executeScript(
                    verifyScript,
                    Collections.singletonList(PREFIX_TOKEN + token),
                    String.valueOf(expire)
            );
        } catch (Exception e) {
            log.error("Token 校验异常", e);
            throw new BizException(R.CODE_UNAUTHORIZED, "登录服务暂不可用");
        }

        if (result == null || result.size() < 3) {
            log.info("[AUTH-TOKEN] ✗ 校验失败 Lua 返回异常 token={}", TokenMask.mask(token));
            throw new BizException(R.CODE_UNAUTHORIZED, "登录已失效，请重新登录");
        }

        Object statusObj = result.get(2);
        int status = statusObj == null ? 0 : Integer.parseInt(statusObj.toString());
        if (status == 0) {
            log.info("[AUTH-TOKEN] ✗ 校验失败 token 不存在 token={}", TokenMask.mask(token));
            throw new BizException(R.CODE_UNAUTHORIZED, "登录已失效，请重新登录");
        }

        String userId = result.get(0) == null ? null : result.get(0).toString();

        if (status == 2) {
            // user:auth 缓存丢失，回查 DB 重建并回写 Redis
            if (userId == null) {
                log.info("[AUTH-TOKEN] ✗ 校验失败 userId 为空 token={}", TokenMask.mask(token));
                throw new BizException(R.CODE_UNAUTHORIZED, "登录已失效，请重新登录");
            }
            log.info("[AUTH-TOKEN] ▶ user:auth 缓存丢失，DB 重建 userId={}", userId);
            LoginUser rebuilt = loginUserRebuilder.rebuildLoginUser(Long.parseLong(userId));
            if (rebuilt == null) {
                log.info("[AUTH-TOKEN] ✗ 校验失败 DB 重建返回空 userId={}", userId);
                throw new BizException(R.CODE_UNAUTHORIZED, "登录已失效，请重新登录");
            }
            cacheAuth(rebuilt);
            log.info("[AUTH-TOKEN] ✓ DB 重建成功并回写 Redis userId={}, 角色数={}",
                    userId, rebuilt.getRoles() == null ? 0 : rebuilt.getRoles().size());
            return rebuilt;
        }

        // status == 1：正常路径
        String authJson = result.get(1) == null ? null : result.get(1).toString();
        if (userId == null || authJson == null) {
            log.info("[AUTH-TOKEN] ✗ 校验失败 authJson 缺失 token={}", TokenMask.mask(token));
            throw new BizException(R.CODE_UNAUTHORIZED, "登录已失效，请重新登录");
        }
        log.info("[AUTH-TOKEN] ✓ 校验通过 userId={}, 滑动过期={}s", userId, expire);

        // JSON 反序列化
        try {
            return JsonUtil.parse(authJson, LoginUser.class);
        } catch (Exception e) {
            log.error("登录态 JSON 解析失败，主动失效 token={}, userId={}", TokenMask.mask(token), userId, e);
            try {
                redisUtil.executeScript(logoutScript, Collections.emptyList(), token);
            } catch (Exception ignored) {
                // 清理失败不影响主流程
            }
            throw new BizException(R.CODE_UNAUTHORIZED, "登录态数据异常，请重新登录");
        }
    }

    /**
     * 回写 user:auth:{userId}，并同步续期 user:token
     */
    private void cacheAuth(LoginUser user) {
        if (user == null || user.getUserId() == null) {
            return;
        }
        String userId = String.valueOf(user.getUserId());
        try {
            String authJson = JsonUtil.toJson(user);
            redisUtil.set(PREFIX_AUTH + userId, authJson, expire);
            redisUtil.expire(PREFIX_UTOKEN + userId, expire);
        } catch (Exception e) {
            log.error("回写 user:auth 失败 userId={}", userId, e);
            throw new BizException(R.CODE_UNAUTHORIZED, "登录服务暂不可用");
        }
    }

    // ============== 登录态写入/失效 ==============

    /**
     * 为指定用户创建 token（Lua 原子执行：写 3 个 key + 清旧 token 链）
     */
    public String createToken(LoginUser user) {
        if (user == null || user.getUserId() == null) {
            log.info("[AUTH-TOKEN] ✗ 签发失败 user 为空");
            throw new BizException("用户信息不完整，无法签发 token");
        }
        String token = generateToken();
        String userId = String.valueOf(user.getUserId());

        // 序列化登录态
        String authJson;
        try {
            authJson = JsonUtil.toJson(user);
        } catch (Exception e) {
            log.error("登录态序列化失败", e);
            throw new BizException("登录服务暂不可用");
        }

        // Lua 原子执行
        List<?> result;
        try {
            result = redisUtil.executeScript(
                    createScript,
                    Collections.emptyList(),
                    token, userId, authJson, String.valueOf(expire)
            );
        } catch (Exception e) {
            log.error("签发 token 失败", e);
            throw new BizException("登录服务暂不可用");
        }

        String oldToken = "";
        String oldDeleted = "0";
        if (result != null && result.size() >= 2 && result.get(1) != null) {
            oldToken = result.get(1).toString();
        }
        if (result != null && result.size() >= 3 && result.get(2) != null) {
            oldDeleted = result.get(2).toString();
        }
        log.info("[AUTH-TOKEN] ✓ 签发 token={}, userId={}, ttl={}s, 旧token={}, 旧token映射已清理={}",
                TokenMask.mask(token), userId, expire,
                oldToken.isEmpty() ? "<无>" : TokenMask.mask(oldToken),
                "1".equals(oldDeleted));
        return token;
    }

    /**
     * 退出登录（Lua 原子执行：一次性清 3 个 key）
     */
    public void logout(String token) {
        if (token == null || token.isEmpty()) {
            log.info("[AUTH-TOKEN] · 退出跳过：token 为空");
            return;
        }
        try {
            String userId = redisUtil.executeScript(
                    logoutScript,
                    Collections.emptyList(),
                    token
            );
            log.info("[AUTH-TOKEN] ✓ 退出清理 token={}, userId={}", TokenMask.mask(token), userId);
        } catch (Exception e) {
            log.error("退出登录失败，token={}", TokenMask.mask(token), e);
        }
    }

    /**
     * 踢人下线：根据 userId 强制清除其登录态
     */
    public void kickOut(Long userId) {
        if (userId == null) {
            return;
        }
        try {
            String id = String.valueOf(userId);
            List<?> result = redisUtil.executeScript(
                    kickOutScript,
                    Collections.singletonList(PREFIX_UTOKEN + id)
            );
            if (result == null || result.size() < 2
                    || result.get(0) == null || result.get(0).toString().isEmpty()) {
                log.info("[AUTH-TOKEN] · 踢人跳过：userId={} 无活跃 token", userId);
                return;
            }
            String actualUserId = String.valueOf(result.get(0));
            String token = String.valueOf(result.get(1));
            log.info("[AUTH-TOKEN] ✓ 踢人 userId={}, token={}, 反查 userId={}",
                    userId, TokenMask.mask(token), actualUserId);
        } catch (Exception e) {
            log.error("踢人下线失败，userId={}", userId, e);
        }
    }

    /**
     * 主动失效某用户缓存的登录态（用于权限变更场景）
     * <p>
     * 仅删除 user:auth:{userId}，token 仍有效；用户下次请求时 AuthInterceptor 会发现
     * user:auth 缺失而重新从 DB 加载，从而实现权限实时生效。
     */
    public void invalidateAuthCache(Long userId) {
        if (userId == null) {
            return;
        }
        try {
            redisUtil.del(PREFIX_AUTH + String.valueOf(userId));
        } catch (Exception e) {
            log.error("失效用户登录态缓存失败，userId={}", userId, e);
        }
    }

    /**
     * 从 DB 重建登录态并回写 Redis（刷新 roles / perms 等）
     */
    public LoginUser refreshAuthFromDb(Long userId) {
        if (userId == null) {
            throw new BizException(R.CODE_UNAUTHORIZED, "登录已失效，请重新登录");
        }
        LoginUser rebuilt = loginUserRebuilder.rebuildLoginUser(userId);
        if (rebuilt == null) {
            throw new BizException(R.CODE_UNAUTHORIZED, "登录已失效，请重新登录");
        }
        cacheAuth(rebuilt);
        return rebuilt;
    }

    /**
     * 生成 token 字符串："tk_" + 32 位 UUID（去横线）
     */
    private String generateToken() {
        return TOKEN_PREFIX + UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * R 常量引用
     */
    private static class R {
        static final int CODE_UNAUTHORIZED = 401;
    }
}
