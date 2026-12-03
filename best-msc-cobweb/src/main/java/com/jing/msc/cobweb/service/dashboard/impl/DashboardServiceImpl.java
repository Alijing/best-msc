package com.jing.msc.cobweb.service.dashboard.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jing.msc.cobweb.entity.book.Novel;
import com.jing.msc.cobweb.entity.video.VideoPerformer;
import com.jing.msc.cobweb.entity.video.VideoTaste;
import com.jing.msc.cobweb.service.book.NovelService;
import com.jing.msc.cobweb.service.dashboard.DashboardService;
import com.jing.msc.cobweb.service.video.VideoPerformerService;
import com.jing.msc.cobweb.service.video.VideoTasteService;
import com.jing.msc.cobweb.vo.dashboard.DashboardMetric;
import com.jing.msc.cobweb.vo.dashboard.DashboardOverview;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.function.BiFunction;

/**
 * 仪表盘聚合：存量 + 本周/上周新增环比
 */
@Service("dashboardService")
public class DashboardServiceImpl implements DashboardService {

    @Resource(name = "videoPerformerService")
    private VideoPerformerService performerService;

    @Resource(name = "videoTasteService")
    private VideoTasteService videoTasteService;

    @Resource(name = "novelService")
    private NovelService novelService;

    @Override
    public DashboardOverview overview() {
        LocalDateTime thisWeekStart = LocalDate.now()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .atStartOfDay();
        LocalDateTime lastWeekStart = thisWeekStart.minusWeeks(1);
        LocalDateTime now = LocalDateTime.now();

        DashboardMetric performer = buildMetric(
                performerService.count(),
                countPerformerBetween(thisWeekStart, now),
                countPerformerBetween(lastWeekStart, thisWeekStart)
        );
        DashboardMetric video = buildMetric(
                videoTasteService.count(),
                countTasteBetween(thisWeekStart, now),
                countTasteBetween(lastWeekStart, thisWeekStart)
        );
        DashboardMetric novel = buildMetric(
                novelService.count(),
                countNovelBetween(thisWeekStart, now),
                countNovelBetween(lastWeekStart, thisWeekStart)
        );
        return new DashboardOverview(performer, video, novel, DashboardMetric.unavailable());
    }

    //========================================私有方法========================================

    /** 组装单项指标 */
    private DashboardMetric buildMetric(long total, long weekNew, long lastWeekNew) {
        return DashboardMetric.of(total, weekNew, calcWowPercent(weekNew, lastWeekNew));
    }

    /**
     * 周环比百分比：(本周新增 - 上周新增) / 上周新增 * 100；上周为 0 且本周有新增返回 null
     */
    private Double calcWowPercent(long weekNew, long lastWeekNew) {
        if (lastWeekNew == 0L) {
            return weekNew == 0L ? 0.0D : null;
        }
        return BigDecimal.valueOf(weekNew - lastWeekNew)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(lastWeekNew), 1, RoundingMode.HALF_UP)
                .doubleValue();
    }

    /** 演员按 gmt_create 区间计数，区间为 [start, end) */
    private long countPerformerBetween(LocalDateTime start, LocalDateTime end) {
        return countBetween(start, end, (s, e) -> performerService.count(
                new LambdaQueryWrapper<VideoPerformer>()
                        .ge(VideoPerformer::getGmtCreate, s)
                        .lt(VideoPerformer::getGmtCreate, e)
        ));
    }

    /** 作品按 gmt_create 区间计数，区间为 [start, end) */
    private long countTasteBetween(LocalDateTime start, LocalDateTime end) {
        return countBetween(start, end, (s, e) -> videoTasteService.count(
                new LambdaQueryWrapper<VideoTaste>()
                        .ge(VideoTaste::getGmtCreate, s)
                        .lt(VideoTaste::getGmtCreate, e)
        ));
    }

    /** 小说按 create_time 区间计数，区间为 [start, end) */
    private long countNovelBetween(LocalDateTime start, LocalDateTime end) {
        return countBetween(start, end, (s, e) -> novelService.count(
                new LambdaQueryWrapper<Novel>()
                        .ge(Novel::getCreateTime, s)
                        .lt(Novel::getCreateTime, e)
        ));
    }

    private long countBetween(LocalDateTime start, LocalDateTime end,
                              BiFunction<LocalDateTime, LocalDateTime, Long> counter) {
        Long count = counter.apply(start, end);
        return count == null ? 0L : count;
    }
}
