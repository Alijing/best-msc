package com.jing.msc.cobweb.vo.sys;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author : jing
 * @since : 2024/11/27 11:30
 */
@Data
@NoArgsConstructor
@Schema(name = "MenuSimpleInfo", title = "系统菜单", description = "菜单简要信息")
public class MenuSimpleInfo {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "上级Id")
    private Long parentId;

    @Schema(description = "菜单名称")
    private String name;

    @Schema(description = "菜单类型：1目录 2菜单 3按钮(预留)")
    private Integer type;

    @Schema(description = "该菜单可配置的按钮权限，如 [\"query\",\"add\"]")
    private List<String> permission;

    @Schema(description = "子菜单")
    private List<MenuSimpleInfo> children;

    public MenuSimpleInfo(Long parentId, Long id, String name) {
        this.parentId = parentId;
        this.id = id;
        this.name = name;
    }

}
