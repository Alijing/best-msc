package com.jing.msc.cobweb.util;

import org.springframework.security.crypto.bcrypt.BCrypt;

/**
 * BCrypt 密码工具
 * <p>
 * 封装 BCrypt 加解密操作，对外提供静态方法。统一在 {@code password} 字段使用。
 * <p>
 * 强度固定为 10，约 100ms/次，平衡安全与性能。
 * <p>
 * 注意：{@link BCrypt} 每次加密会生成不同盐，因此密文不同。校验时由 BCrypt 内部对比盐与原文。
 *
 * @author jing
 */
public final class PasswordUtil {

    /**
     * BCrypt 强度（4~31，数值越大越慢越安全）
     */
    public static final int STRENGTH = 10;

    private PasswordUtil() {
        // 工具类，禁止实例化
    }

    /**
     * 对明文密码进行 BCrypt 加密
     *
     * @param rawPassword 明文密码
     * @return BCrypt 密文
     * @throws IllegalArgumentException 当明文为 null 或为空时
     */
    public static String encrypt(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("明文密码不能为空");
        }
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(STRENGTH));
    }

    /**
     * 校验明文密码与密文是否匹配
     *
     * @param rawPassword          明文密码
     * @param encryptedPassword BCrypt 密文
     * @return true 匹配；false 不匹配
     */
    public static boolean matches(String rawPassword, String encryptedPassword) {
        if (rawPassword == null || rawPassword.isEmpty()
                || encryptedPassword == null || encryptedPassword.isEmpty()) {
            return false;
        }
        try {
            return BCrypt.checkpw(rawPassword, encryptedPassword);
        } catch (IllegalArgumentException e) {
            // 密文格式非法（如历史明文迁移中混入的非 BCrypt 字符串）
            return false;
        }
    }
}
