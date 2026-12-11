package com.jing.msc.cobweb.vo.sys;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 角色菜单权限树节点（全量菜单 + 当前角色勾选回显）
 *
 * @author : jing
 * @since : 2026/11/12
 */
@Data
@Schema(description = "角色菜单权限树节点")
public class RoleMenuTreeNode implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "菜单id")
    private Long id;

    @Schema(description = "上级菜单id")
    private Long parentId;

    @Schema(description = "菜单名称")
    private String name;

    @Schema(description = "菜单类型：1目录 2菜单 3按钮(预留)")
    private Integer type;

    @Schema(description = "是否已授权该菜单")
    private Boolean checked;

    @Schema(description = "该菜单可勾选的操作权限（来自菜单配置）")
    private List<String> availablePermissions = new ArrayList<>();

    @Schema(description = "已选操作权限，如 [\"query\",\"add\"]；仅可见时为空数组")
    private List<String> permissions = new ArrayList<>();

    @Schema(description = "子菜单")
    private List<RoleMenuTreeNode> children = new ArrayList<>();

}
