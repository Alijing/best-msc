package com.jing.msc.cobweb.config;

import com.jing.msc.cobweb.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

import javax.annotation.PostConstruct;

/**
 * Redis 配置
 * <p>
 * 初始化 RedisUtil 中的静态字段
 *
 * @author jing
 */
@Slf4j
@Configuration
public class RedisConfig {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @PostConstruct
    public void init() {
        RedisUtil.setStringRedisTemplate(stringRedisTemplate);
        log.info("[REDIS-INIT] RedisUtil 静态字段初始化完成");
    }
}
