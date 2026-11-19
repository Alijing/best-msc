package com.jing.msc.cobweb.entity.sys;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.jing.msc.cobweb.enums.sys.I18nEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * <p>
 * 系统权限信息表
 * </p>
 *
 * @author jing
 * @since 2024-07-04 16:04:54
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("sys_menu_name")
@Schema(name = "MenuName", title = "系统菜单", description = "系统菜单名称表")
public class MenuName implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "菜单Id")
    @TableField("menu_id")
    private Long menuId;

    @Schema(description = "语言类型")
    @TableField("i18n_id")
    private I18nEnum i18nId;

    @Schema(description = "菜单名称")
    @TableField("name")
    private String name;


    @Override
    public String toString() {
        return "Menu{ name='" + name + " }";
    }

}
