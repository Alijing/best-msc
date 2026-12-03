package com.jing.msc.cobweb.controller.dashboard;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.github.xiaoymin.knife4j.annotations.ApiSupport;
import com.jing.common.core.base.R;
import com.jing.common.log.aspect.WebLog;
import com.jing.common.log.oper.annotation.OperLog;
import com.jing.common.log.oper.annotation.OperType;
import com.jing.msc.cobweb.service.dashboard.DashboardService;
import com.jing.msc.cobweb.vo.dashboard.DashboardOverview;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 仪表盘接口
 *
 * @author : jing
 * @since : 2026/4/1
 */
@RestController
@ApiSupport(order = 5)
@Tag(name = "仪表盘", description = "首页概览统计")
@RequestMapping("/dashboard")
public class DashboardController {

    @Resource(name = "dashboardService")
    private DashboardService dashboardService;

    @WebLog(description = "仪表盘概览")
    @OperLog(module = "仪表盘", title = "仪表盘概览", type = OperType.QUERY)
    @Operation(summary = "仪表盘概览", description = "演员/作品/小说存量与周环比；访问量暂无数据源时 available=false")
    @ApiOperationSupport(author = "Jing", order = 1)
    @GetMapping("/overview")
    public R<DashboardOverview> overview() {
        return R.ok(dashboardService.overview());
    }
}
