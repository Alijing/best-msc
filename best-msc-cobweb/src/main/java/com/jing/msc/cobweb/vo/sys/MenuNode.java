package com.jing.msc.cobweb.vo.sys;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author : jing
 * @since : 2026/3/20 11:41
 * 菜单节点
 */
@Data
@NoArgsConstructor
@Schema(description = "菜单节点")
public class MenuNode {

    @Schema(description = "菜单id")
    private Long id;

    @Schema(description = "上级菜单id")
    private Long parentId;

    @Schema(description = "菜单名称")
    private String name;

    @Schema(description = "菜单路径")
    private String path;

    @Schema(description = "菜单类型：1目录 2菜单 3按钮(预留)")
    private Integer type;

    @Schema(description = "菜单图标")
    private String icon;

    @Schema(description = "权限key")
    private String permKey;

    @Schema(description = "该菜单可配置的按钮权限，如 [\"query\",\"add\"]")
    private List<String> permission;

    @Schema(description = "状态：1启用 0禁用")
    private Integer status;

    @Schema(description = "排序")
    private Double sort;

    @Schema(description = "子菜单")
    private List<MenuNode> children;

}
