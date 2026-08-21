package com.jing.msc.cobweb.entity.sys.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author : jing
 * @since : 2026/3/20 11:41
 * 菜单节点
 */
@Data
@AllArgsConstructor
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

    @Schema(description = "菜单图标")
    private String icon;

    @Schema(description = "子菜单")
    private List<MenuNode> children;

}
