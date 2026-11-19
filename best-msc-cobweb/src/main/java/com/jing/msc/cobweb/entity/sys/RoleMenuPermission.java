package com.jing.msc.cobweb.entity.sys;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 角色与菜单权限（统一表：一行一菜单）
 * <p>
 * permission 为 JSON 数组，如 ["query","add"]；null / [] 表示仅菜单可见。
 * 业务唯一键：(role_id, menu_id)
 *
 * @author : jing
 * @since : 2024/11/21 17:29
 */
@Data
@TableName(value = "sys_role_menu_permission", autoResultMap = true)
@Schema(name = "RoleMenuPermission", title = "角色与菜单权限", description = "角色与菜单权限表")
public class RoleMenuPermission implements Serializable {

    private static final long serialVersionUID = 745758764023381877L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "角色id")
    @TableField("role_id")
    private Long roleId;

    @Schema(description = "菜单id")
    @TableField("menu_id")
    private Long menuId;

    @Schema(description = "菜单权限 JSON 数组，空表示仅可见")
    @TableField(value = "permission", typeHandler = JacksonTypeHandler.class)
    private List<String> permission;

}
