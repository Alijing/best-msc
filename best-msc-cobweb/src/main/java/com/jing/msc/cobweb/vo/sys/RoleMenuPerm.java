package com.jing.msc.cobweb.vo.sys;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author : jing
 * @since : 2024/11/21 19:25
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "角色与菜单的权限信息")
public class RoleMenuPerm implements Serializable {

    private static final long serialVersionUID = -5775275551816468192L;

    @Schema(description = "角色id")
    private Long roleId;

    @Schema(description = "菜单id")
    private Long menuId;

    @Schema(description = "权限数组，如 [\"query\",\"add\"]；空或 null 表示仅菜单可见")
    private List<String> permission;

}
