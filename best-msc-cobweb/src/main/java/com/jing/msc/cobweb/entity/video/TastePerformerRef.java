package com.jing.msc.cobweb.entity.video;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 视频演员关联表
 * @author : jing 
 * @since : 2026/5/26 13:48
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("video_taste_performer_ref")
@Schema(description = "视频演员关联表")
public class TastePerformerRef implements Serializable {

    private static final long serialVersionUID = -7515499645932903153L;

    @Schema(description = "自增主键")
    @TableId(value = "`id`", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "视频Id")
    @TableField("`taste_id`")
    private Long tasteId;

    @Schema(description = "演员Id")
    @TableField("`performer_id`")
    private Long performerId;

}
