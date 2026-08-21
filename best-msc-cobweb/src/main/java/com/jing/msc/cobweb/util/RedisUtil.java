package com.jing.msc.cobweb.util;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

/**
 * Redis 工具类（静态门面）
 * <p>
 * 业务相关原子操作（如登录 token 签发的 Lua 链）请保留在业务 Service 中，
 * 本工具类不承载业务规则，只承接通用数据访问。
 *
 * @author jing
 */
public final class RedisUtil {

    private static StringRedisTemplate stringRedisTemplate;

    private RedisUtil() {
        // 工具类，禁止实例化
    }

    /**
     * 注入 StringRedisTemplate
     */
    public static void setStringRedisTemplate(StringRedisTemplate template) {
        stringRedisTemplate = template;
    }

    /**
     * 执行 Lua 脚本
     *
     * @param script 业务方构造的脚本实例
     * @param keys   Redis Key 列表
     * @param args   脚本参数
     * @return 脚本返回值
     */
    @SuppressWarnings("unchecked")
    public static <T> T executeScript(RedisScript<T> script, List<String> keys, Object... args) {
        return (T) stringRedisTemplate.execute(script, keys, args);
    }

    /**
     * 删除缓存
     */
    public static void del(String... keys) {
        stringRedisTemplate.delete(Arrays.asList(keys));
    }

    /**
     * 递增
     */
    public static Long incr(String key) {
        return stringRedisTemplate.opsForValue().increment(key);
    }

    /**
     * 设置过期时间
     */
    public static Boolean expire(String key, long seconds) {
        return stringRedisTemplate.expire(key, Duration.ofSeconds(seconds));
    }
}
