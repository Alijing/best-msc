package com.jing.msc.cobweb.entity.sys;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 *
 * </p>
 *
 * @author jing
 * @since 2024-08-21 10:48:22
 */
@Data
@TableName("sys_dict")
@Schema(name = "Dict", title = "系统字典表", description = "系统字典表")
public class Dict implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "自增主键")
    @TableId(value = "`id`", type = IdType.ASSIGN_ID)
    private Long id;

    @NotEmpty(message = "字典编码不能为空")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "字典编码只能是包含数字、字母和下划线的组合")
    @Schema(description = "字典编码")
    @TableField("`code`")
    private String code;

    @NotNull(message = "字典类型不能为空")
    @Min(value = 0, message = "字典类型只能是0或1")
    @Max(value = 1, message = "字典类型只能是0或1")
    @Schema(description = "字典类型，0：系统类，1：业务类")
    @TableField("`type`")
    private Integer type;

    @Min(value = 0, message = "字典数据结构只能是0或1")
    @Max(value = 1, message = "字典数据结构只能是0或1")
    @Schema(description = "数据结构，0：列表，1：树形。默认0")
    @TableField("`structure`")
    private Integer structure;

    @Schema(description = "字典描述")
    @TableField("`desc`")
    private String desc;

    @Schema(description = "创建人Id")
    @TableField(value = "`creator_id`", fill = FieldFill.INSERT)
    private Long creatorId;

    @Schema(description = "创建时间")
    @TableField(value = "`create_time`", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "修改人Id")
    @TableField(value = "`reviser_id`", fill = FieldFill.INSERT_UPDATE)
    private Long reviserId;

    @Schema(description = "修改时间")
    @TableField(value = "`revision_time`", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime revisionTime;

    @Schema(description = "数据逻辑标识（0：正常，1：已删除）默认：0")
    @TableField("`logic_del`")
    @TableLogic
    private Integer logicDel;

    @Schema(description = "乐观锁")
    @TableField("`version`")
    private Integer version;

}
