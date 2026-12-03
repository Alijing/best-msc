package com.jing.msc.cobweb.controller.crawl;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.github.xiaoymin.knife4j.annotations.ApiSupport;
import com.jing.common.core.base.R;
import com.jing.common.log.aspect.WebLog;
import com.jing.common.log.oper.annotation.OperLog;
import com.jing.common.log.oper.annotation.OperType;
import com.jing.msc.cobweb.dto.crawl.*;
import com.jing.msc.cobweb.service.CrawlingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

/**
 * @author : jing
 * @since : 2024/12/18 15:07
 */
@RestController
@ApiSupport(order = 22)
@Tag(name = "采集数据相关接口", description = "采集数据相关接口")
@RequestMapping("/crawl")
public class CrawlController {

    @Resource(name = "crawlingService")
    private CrawlingService services;

    @WebLog(description = "网页结构分析")
    @OperLog(module = "采集", title = "网页结构分析", type = OperType.OTHER)
    @Operation(summary = "网页结构分析")
    @ApiOperationSupport(author = "Jing", order = 1)
    @PostMapping("webpage/analyze")
    public R<AnalyzeResponse> webpageAnalyze(@RequestBody AnalyzeRequest request) {
        return R.ok(services.analyze(request));
    }

    @WebLog(description = "开启网页数据采集任务")
    @OperLog(module = "采集", title = "开启网页数据采集任务", type = OperType.INSERT)
    @Operation(summary = "开启网页数据采集任务")
    @ApiOperationSupport(author = "Jing", order = 2)
    @PostMapping("webpage/tasks/start")
    public R<TaskCreatedResponse> startCrawlTask(@RequestBody CrawlTaskRequest request) {
        return R.ok(services.startCrawlTask(request));
    }

    @WebLog(description = "移除网页数据采集任务")
    @OperLog(module = "采集", title = "移除网页数据采集任务", type = OperType.DELETE)
    @Operation(summary = "移除网页数据采集任务")
    @ApiOperationSupport(author = "Jing", order = 3)
    @DeleteMapping("webpage/tasks/{taskId}")
    public R<TaskDeleted> removeCrawlTask(@PathVariable String taskId) {
        return R.ok(services.removeCrawlTask(taskId));
    }

    @WebLog(description = "网页数据采集任务状态")
    @OperLog(module = "采集", title = "网页数据采集任务状态", type = OperType.QUERY)
    @Operation(summary = "网页数据采集任务状态")
    @ApiOperationSupport(author = "Jing", order = 3)
    @GetMapping("webpage/tasks/status/{taskId}")
    public R<TaskStatusResponse> taskStatus(@PathVariable String taskId) {
        return R.ok(services.taskStatus(taskId));
    }

    @WebLog(description = "获取网页采集数据")
    @OperLog(module = "采集", title = "获取网页采集数据", type = OperType.QUERY)
    @Operation(summary = "获取网页采集数据")
    @ApiOperationSupport(author = "Jing", order = 3)
    @GetMapping("webpage/tasks/{taskId}/{type}/{targetId}")
    public R<Void> chapters(@PathVariable String taskId, @PathVariable Integer type,
            @PathVariable Long targetId) {
        services.taskChapters(taskId, type, targetId);
        return R.ok();
    }

}
