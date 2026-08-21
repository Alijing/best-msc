package com.jing.msc.cobweb.entity.video.vo;

import com.jing.msc.cobweb.enums.video.VideoStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * <p>
 *
 * </p>
 *
 * @author jing
 * @since 2024-10-25 10:01:03
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "视频 - 情趣视频表")
public class VideoTasteQueryRet implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "自增主键")
    private Long id;

    @Schema(description = "车牌号")
    private String number;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "演员")
    private String performer;

    @Schema(description = "发行时间")
    private LocalDate releaseDate;

    @Schema(description = "评分")
    private Integer rating;

    @Schema(description = "BT链接或下载口令")
    private String magnetUri;

    @Schema(description = "状态，0：未下载，1：已下载，2：已观看")
    private VideoStatusEnum status;

    @Schema(description = "创建时间")
    private LocalDateTime gmtCreate;

}
