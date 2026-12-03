package com.jing.msc.cobweb.service.dashboard;

import com.jing.msc.cobweb.vo.dashboard.DashboardOverview;

/**
 * 仪表盘聚合统计
 */
public interface DashboardService {

    /**
     * 首页四卡概览：演员 / 作品 / 小说 / 访问量
     */
    DashboardOverview overview();
}
