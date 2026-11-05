package com.jing.msc.cobweb.common;

import com.jing.common.core.base.R;
import com.jing.common.core.exception.BizException;
import com.jing.msc.cobweb.vo.LoginUser;

/**
 * 当前登录用户上下文（基于 {@link ThreadLocal}）
 * <p>
 * 在请求处理期间保存当前登录用户信息，供任意层级（Service / Mapper）获取。
 * <p>
 * 使用方式：
 * <pre>
 * // 1. 鉴权拦截器在请求进入时设置
 * UserContext.set(loginUser);
 *
 * // 2. 业务代码中随时获取
 * LoginUser user = UserContext.get();
 * Long userId = UserContext.getUserId();
 *
 * // 3. 鉴权拦截器在请求结束时清除（避免线程复用导致数据污染）
 * UserContext.clear();
 * </pre>
 *
 * @author jing
 */
public final class UserContext {

    /**
     * ThreadLocal 存储
     */
    private static final ThreadLocal<LoginUser> CURRENT_USER = new ThreadLocal<>();

    private UserContext() {
        // 工具类，禁止实例化
    }

    // ============== 基础操作 ==============

    /**
     * 设置当前登录用户
     */
    public static void set(LoginUser loginUser) {
        CURRENT_USER.set(loginUser);
    }

    /**
     * 获取当前登录用户
     *
     * @return 当前登录用户；不存在时返回 null
     */
    public static LoginUser get() {
        return CURRENT_USER.get();
    }

    /**
     * 清除当前登录用户
     * <p>
     * 必须在拦截器的 afterCompletion 中调用，防止内存泄漏与线程污染。
     */
    public static void clear() {
        CURRENT_USER.remove();
    }

    // ============== 便捷获取 ==============

    /**
     * 获取当前用户 ID
     */
    public static Long getUserId() {
        LoginUser user = get();
        return user == null ? null : user.getUserId();
    }

    /**
     * 获取当前用户名
     */
    public static String getUsername() {
        LoginUser user = get();
        return user == null ? null : user.getUsername();
    }

    /**
     * 获取当前用户昵称
     */
    public static String getNickname() {
        LoginUser user = get();
        return user == null ? null : user.getNickname();
    }

    // ============== 权限校验便捷方法 ==============

    /**
     * 判断当前用户是否拥有指定权限
     *
     * @param perm 权限标识，如 {@code sys:user:add}
     */
    public static boolean hasPerm(String perm) {
        LoginUser user = get();
        return user != null && user.hasPerm(perm);
    }

    /**
     * 判断当前用户是否拥有指定角色
     *
     * @param role 角色编码，如 {@code admin}
     */
    public static boolean hasRole(String role) {
        LoginUser user = get();
        return user != null && user.hasRole(role);
    }

    /**
     * 要求当前用户已登录（未登录时抛出业务异常）
     */
    public static LoginUser requireLogin() {
        LoginUser user = get();
        if (user == null) {
            throw new BizException(R.CODE_UNAUTHORIZED, "未登录或登录已失效");
        }
        return user;
    }
}
