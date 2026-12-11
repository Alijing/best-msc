package com.jing.msc.cobweb.vo.sys;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 用户权限行：菜单 permKey + 角色已授权按钮操作
 */
@Data
@Schema(description = "用户权限行（菜单标识 + 已授权按钮）")
public class UserPermRow implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "菜单权限标识")
    private String permKey;

    @Schema(description = "已授权按钮操作，如 [\"query\",\"add\"]；空表示仅菜单可见")
    private List<String> permission;

}
