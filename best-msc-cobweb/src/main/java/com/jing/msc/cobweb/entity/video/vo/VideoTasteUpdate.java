package com.jing.msc.cobweb.entity.video.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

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
@Schema(description = "视频 - 情趣视频表更新")
public class VideoTasteUpdate implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "自增主键")
    private Long id;

    @NotEmpty(message = "车牌号不能为空")
    @Schema(description = "车牌号")
    private String number;

    @NotEmpty(message = "名称不能为空")
    @Schema(description = "名称")
    private String name;

    @NotEmpty(message = "演员不能为空")
    @Schema(description = "演员")
    private List<Long> performer;

    @Schema(description = "发行时间")
    private LocalDate releaseDate;

    @Schema(description = "评分")
    private Integer rating;

    @Schema(description = "BT链接或下载口令")
    private String magnetUri;

    @Schema(description = "状态，0：未下载，1：已下载，2：已观看")
    private Integer status;

}
