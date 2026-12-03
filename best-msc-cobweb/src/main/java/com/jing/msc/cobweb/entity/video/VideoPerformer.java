package com.jing.msc.cobweb.entity.video;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * <p>
 * 演员信息表
 * </p>
 *
 * @author jing
 * @since 2026-04-03
 */
@Data
@TableName("video_performer")
@Schema(description = "演员信息表")
public class VideoPerformer implements Serializable {

    private static final long serialVersionUID = -994435220419599808L;

    @Schema(description = "自增主键")
    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;

    @NotEmpty(message = "姓名不能为空")
    @Schema(description = "姓名")
    @TableField("`name`")
    private String name;

    @Schema(description = "英文名")
    @TableField("`en_us_name`")
    private String enUsName;

    @Schema(description = "出生日期")
    @TableField("`birthday`")
    private LocalDate birthday;

    @Schema(description = "出道日期")
    @TableField("`debut_date`")
    private LocalDate debutDate;

    @Schema(description = "身高")
    @TableField("`height`")
    private Integer height;

    @Schema(description = "胸围")
    @TableField("`bust`")
    private Double bust;

    @Schema(description = "腰围")
    @TableField("`waist`")
    private Double waist;

    @Schema(description = "臀围")
    @TableField("`hips`")
    private Double hips;

    @Schema(description = "罩杯")
    @TableField("`cup`")
    private String cup;

    @Schema(description = "爱好")
    @TableField("`hobby`")
    private String hobby;

    @Schema(description = "备注")
    @TableField("`remark`")
    private String remark;

    @Schema(description = "创建者用户Id")
    @TableField(value = "`gmt_creator`", fill = FieldFill.INSERT)
    private Long gmtCreator;

    @Schema(description = "创建时间")
    @TableField(value = "`gmt_create`", fill = FieldFill.INSERT)
    private LocalDateTime gmtCreate;

    @Schema(description = "更新时间")
    @TableField(value = "`gmt_modified`", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime gmtModified;

}
