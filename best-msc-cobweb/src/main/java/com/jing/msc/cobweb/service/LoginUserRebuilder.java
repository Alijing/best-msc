package com.jing.msc.cobweb.service;

import com.jing.msc.cobweb.vo.LoginUser;

/**
 * 从 DB 重建登录态，供 Token 校验在 user:auth 缓存丢失时回源。
 * <p>
 * 由独立实现类完成，避免 AuthService ↔ TokenService 循环依赖。
 */
public interface LoginUserRebuilder {

    /**
     * 按用户 ID 从数据库重建 {@link LoginUser}
     *
     * @param userId 用户 ID
     * @return 登录态；用户不存在或已禁用时返回 null
     */
    LoginUser rebuildLoginUser(Long userId);
}
