package com.jing.msc.cobweb.entity.secutity;

import com.jing.msc.cobweb.entity.sys.vo.MenuNode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author : jing
 * @since : 2026/3/20 13:58
 * 当前登录用户信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "登录成功后的用户信息")
public class UserDetail {

    @Schema(description = "用户id")
    private Long id;

    @Schema(description = "账号")
    private String account;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "角色")
    private String role;

    @Schema(description = "菜单")
    private List<MenuNode> menus;

    @Schema(description = "权限")
    private List<String> permission;


}
