package com.jing.msc.cobweb.util;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

/**
 * Redis 通用数据访问（Spring Bean 注入）
 * <p>
 * 业务相关原子操作（如登录 token 签发的 Lua 链）请保留在业务 Service 中，
 * 本工具类不承载业务规则，只承接通用数据访问。
 *
 * @author jing
 */
@Component
public class RedisUtil {

    private final StringRedisTemplate stringRedisTemplate;

    public RedisUtil(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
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
    public <T> T executeScript(RedisScript<T> script, List<String> keys, Object... args) {
        return (T) stringRedisTemplate.execute(script, keys, args);
    }

    /**
     * 写入字符串缓存（带过期秒数）
     */
    public void set(String key, String value, long seconds) {
        stringRedisTemplate.opsForValue().set(key, value, Duration.ofSeconds(seconds));
    }

    /**
     * 删除缓存
     */
    public void del(String... keys) {
        stringRedisTemplate.delete(Arrays.asList(keys));
    }

    /**
     * 递增
     */
    public Long incr(String key) {
        return stringRedisTemplate.opsForValue().increment(key);
    }

    /**
     * 设置过期时间
     */
    public Boolean expire(String key, long seconds) {
        return stringRedisTemplate.expire(key, Duration.ofSeconds(seconds));
    }
}
