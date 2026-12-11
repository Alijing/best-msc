package com.jing.msc.cobweb.vo;

import com.jing.msc.cobweb.vo.sys.MenuNode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 登录响应
 * <p>
 * 登录成功后返回的 token、用户信息、角色、权限和菜单树
 *
 * @author jing
 */
@Data
@Schema(title = "登录响应", description = "登录成功后返回的 token、用户信息、角色、权限和菜单树")
public class LoginResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "登录凭证（tk_ + 32 位 UUID）", example = "tk_xxxxxxxx")
    private String token;

    @Schema(description = "用户 id", example = "1")
    private Long userId;

    @Schema(description = "登录名", example = "admin")
    private String username;

    @Schema(description = "昵称", example = "超级管理员")
    private String nickname;

    @Schema(description = "头像 URL")
    private String avatar;

    @Schema(description = "角色编码集合", example = "[\"admin\"]")
    private List<String> roles;

    @Schema(description = "权限标识集合（去重）：含菜单 permKey 与按钮 permKey:action，如 [\"sys:user\",\"sys:user:add\"]")
    private List<String> perms;

    @Schema(description = "菜单树")
    private List<MenuNode> menus;
}
