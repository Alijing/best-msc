package com.jing.msc.cobweb.util;

/**
 * Token 日志脱敏
 */
public final class TokenMask {

    private TokenMask() {
    }

    /**
     * 仅保留前缀与末尾少量字符，避免日志泄露完整凭证
     */
    public static String mask(String token) {
        if (token == null || token.isEmpty()) {
            return "<空>";
        }
        if (token.length() <= 10) {
            return token.charAt(0) + "***";
        }
        return token.substring(0, 6) + "..." + token.substring(token.length() - 4);
    }
}
