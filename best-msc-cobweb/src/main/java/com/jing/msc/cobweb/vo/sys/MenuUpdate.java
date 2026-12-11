package com.jing.msc.cobweb.vo.sys;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * @author : jing
 * @since : 2026/4/24 14:33
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "菜单新增/编辑")
public class MenuUpdate {

    @Schema(description = "菜单id")
    private Long id;

    @Schema(description = "上级菜单id，根节点为0")
    private Long parentId = 0L;

    @NotNull(message = "菜单类型不能为空")
    @Schema(description = "菜单类型：1目录 2菜单（3按钮预留）")
    private Integer type;

    @NotEmpty(message = "菜单名称不能为空")
    @Schema(description = "菜单名称国际化")
    private List<DictNode> i18ns;

    @NotEmpty(message = "菜单路径不能为空")
    @Schema(description = "菜单路径")
    private String path;

    @NotEmpty(message = "菜单图标不能为空")
    @Schema(description = "菜单图标")
    private String icon;

    @Schema(description = "权限key；菜单建议必填，目录可选")
    private String permKey;

    @Schema(description = "该菜单可配置的按钮权限，如 [\"query\",\"add\",\"modify\",\"delete\"]；目录传空")
    private List<String> permission;

    @Schema(description = "状态：1启用 0禁用")
    private Integer status = 1;

    @Schema(description = "排序")
    private Double sort;

}
