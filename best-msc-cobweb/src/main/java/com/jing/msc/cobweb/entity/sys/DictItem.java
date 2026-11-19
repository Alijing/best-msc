package com.jing.msc.cobweb.entity.sys;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 *
 * </p>
 *
 * @author jing
 * @since 2024-08-21 10:48:22
 */
@Data
@TableName("sys_dict_item")
@Schema(name = "DictItem", title = "系统字典-字典项信息表", description = "系统字典-字典项信息表")
public class DictItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "自增主键")
    @TableId(value = "`id`", type = IdType.ASSIGN_ID)
    private Long id;

    @NotNull(message = "字典Id不能为空")
    @Schema(description = "字典Id")
    @TableField("`dict_id`")
    private Long dictId;

    @Schema(description = "父级字典项Id，根节点为0。列表型字典固定为0")
    @TableField("`parent_id`")
    private Long parentId;

    @NotEmpty(message = "字典项值不能为空")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "字典项值只能是包含数字、字母和下划线的组合")
    @Schema(description = "字典项值")
    @TableField("`val`")
    private String val;

    @NotEmpty(message = "字典项名称不能为空")
    @Schema(description = "字典项名称")
    @TableField("`name`")
    private String name;

    @Schema(description = "字典项描述")
    @TableField("`desc`")
    private String desc;

    @Schema(description = "排序")
    @TableField("`sort`")
    private BigDecimal sort;

    @NotNull(message = "是否允许修改不能为空")
    @Min(value = 0, message = "是否允许修改只能是0或1")
    @Max(value = 1, message = "是否允许修改只能是0或1")
    @Schema(description = "是否允许修改，0：不能修改，1：允许修改")
    @TableField("`allow_mdf`")
    private Integer allowMdf;

    @NotNull(message = "是否允许删除不能为空")
    @Min(value = 0, message = "是否允许删除只能是0或1")
    @Max(value = 1, message = "是否允许删除只能是0或1")
    @Schema(description = "是否允许删除，0：不能删除，1：允许删除")
    @TableField("`allow_del`")
    private Integer allowDel;

    @Schema(description = "逻辑删除标记（0：默认未删除，1：已删除）")
    @TableField("`logic_del`")
    @TableLogic
    private Integer logicDel;

    @Schema(description = "子字典项，仅树形查询时组装")
    @TableField(exist = false)
    private List<DictItem> children;


}
