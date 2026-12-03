package com.jing.msc.cobweb.vo.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仪表盘概览：演员 / 作品 / 小说 / 访问量
 */
@Schema(description = "仪表盘概览")
public record DashboardOverview(
        @Schema(description = "演员数量（video_performer）")
        DashboardMetric performer,
        @Schema(description = "作品数量（video_taste）")
        DashboardMetric video,
        @Schema(description = "小说数量（novel_info）")
        DashboardMetric novel,
        @Schema(description = "访问量（暂无持久化，available=false）")
        DashboardMetric visit
) {
}
