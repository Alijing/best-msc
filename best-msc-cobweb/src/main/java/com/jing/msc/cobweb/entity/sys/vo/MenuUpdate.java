package com.jing.msc.cobweb.entity.sys.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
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

    @Schema(description = "上级菜单id")
    private Long parentId = 0L;

    @NotEmpty(message = "菜单名称不能为空")
    @Schema(description = "菜单名称国际化")
    private List<DictNode> i18ns;

    @NotEmpty(message = "菜单路径不能为空")
    @Schema(description = "菜单路径")
    private String path;

    @NotEmpty(message = "菜单图标不能为空")
    @Schema(description = "菜单图标")
    private String icon;

    @NotEmpty(message = "权限key不能为空")
    @Schema(description = "权限key")
    private String permKey;

    @Schema(description = "排序")
    @TableField("sort")
    private Double sort;

}
