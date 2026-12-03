package com.jing.msc.cobweb.vo.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仪表盘单项指标（存量 + 周环比）
 */
@Schema(description = "仪表盘单项指标")
public record DashboardMetric(
        @Schema(description = "当前存量总数")
        Long total,
        @Schema(description = "本周新增数量")
        Long weekNew,
        @Schema(description = "相对上周新增的环比百分比；上周为 0 且本周有新增时为 null")
        Double wowPercent,
        @Schema(description = "指标是否可用；访问量等暂无数据源时为 false")
        boolean available
) {

    /** 可统计指标 */
    public static DashboardMetric of(long total, long weekNew, Double wowPercent) {
        return new DashboardMetric(total, weekNew, wowPercent, true);
    }

    /** 暂无数据源的占位指标 */
    public static DashboardMetric unavailable() {
        return new DashboardMetric(null, null, null, false);
    }
}
