package com.jing.msc.cobweb.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 登录态信息（用于 Redis 存储 / ThreadLocal 透传）
 * <p>
 * 应用场景：
 * <ul>
 *   <li>存 Redis（key: {@code user:auth:{userId}}）—— 登录后写入，登出/踢人时清除</li>
 *   <li>存 {@link com.jing.msc.cobweb.common.UserContext}（基于 ThreadLocal）—— 请求处理期间使用</li>
 * </ul>
 * <p>
 * 注：不在此处保存密码等敏感字段。
 *
 * @author jing
 */
@Data
@Schema(title = "登录态信息", description = "用于 Redis 存储 / ThreadLocal 透传")
public class LoginUser implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户 ID", example = "1")
    private Long userId;

    @Schema(description = "登录名（账号）", example = "admin")
    private String username;

    @Schema(description = "昵称（用于前端展示）", example = "超级管理员")
    private String nickname;

    @Schema(description = "头像 URL（可选）")
    private String avatar;

    @Schema(description = "角色编码集合", example = "[\"admin\",\"user\"]")
    private List<String> roles;

    @Schema(description = "权限标识集合：菜单 permKey + 按钮 permKey:action", example = "[\"sys:user\",\"sys:user:add\"]")
    private List<String> perms;

    @Schema(description = "登录时间戳（毫秒）", example = "1700000000000")
    private Long loginTime;

    /**
     * 判断是否拥有指定权限
     *
     * @param perm 权限标识，如 {@code sys:user:add}
     * @return true 拥有；false 不拥有
     */
    public boolean hasPerm(String perm) {
        return perms != null && perms.contains(perm);
    }

    /**
     * 判断是否拥有任意一个指定权限
     *
     * @param perms 待校验的权限列表
     * @return true 拥有其中任意一个；false 都不拥有
     */
    public boolean hasAnyPerm(String... perms) {
        if (this.perms == null || this.perms.isEmpty() || perms == null) {
            return false;
        }
        for (String p : perms) {
            if (this.perms.contains(p)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否拥有指定角色
     *
     * @param role 角色编码，如 {@code admin}
     * @return true 拥有；false 不拥有
     */
    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }
}
