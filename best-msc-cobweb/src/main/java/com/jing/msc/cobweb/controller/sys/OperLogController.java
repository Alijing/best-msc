package com.jing.msc.cobweb.controller.sys;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.github.xiaoymin.knife4j.annotations.ApiSupport;
import com.jing.common.core.base.R;
import com.jing.common.log.aspect.WebLog;
import com.jing.common.log.oper.annotation.OperLog;
import com.jing.common.log.oper.annotation.OperType;
import com.jing.msc.cobweb.common.PageResult;
import com.jing.msc.cobweb.entity.sys.SysOperLog;
import com.jing.msc.cobweb.service.sys.OperLogService;
import com.jing.msc.cobweb.vo.sys.OperLogQueryParam;
import com.jing.msc.cobweb.vo.sys.OperLogStats;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 操作日志管理接口
 *
 * @author jing
 * @since 2026-03-11
 */
@RestController
@ApiSupport(order = 6)
@Tag(name = "操作日志接口", description = "操作日志查询、详情、统计")
@RequestMapping("/sys/oper-log")
public class OperLogController {

    @Resource(name = "operLogService")
    private OperLogService service;  

    @WebLog(description = "分页查询操作日志")
    @OperLog(module = "操作日志", title = "分页查询操作日志", type = OperType.QUERY, saveResponse = false)
    @Operation(summary = "分页查询操作日志")
    @ApiOperationSupport(author = "Jing", order = 1)
    @GetMapping("/list")
    public R<PageResult<SysOperLog>> list(@ModelAttribute OperLogQueryParam query) {
        IPage<SysOperLog> pages = service.pageList(query);
        if (pages.getRecords() == null || pages.getRecords().isEmpty()) {
            return R.ok(PageResult.empty());
        }
        return R.ok(PageResult.of(pages));
    }

    @WebLog(description = "查询操作日志详情")
    @OperLog(module = "操作日志", title = "查询操作日志详情", type = OperType.QUERY, saveResponse = false)
    @Operation(summary = "查询操作日志详情")
    @ApiOperationSupport(author = "Jing", order = 2)
    @GetMapping("/info/{id}")
    public R<SysOperLog> detail(@PathVariable("id") Long id) {
        return R.ok(service.detail(id));
    }

    @WebLog(description = "操作日志统计概览")
    @OperLog(module = "操作日志", title = "操作日志统计概览", type = OperType.QUERY, saveResponse = false)
    @Operation(summary = "操作日志统计概览")
    @ApiOperationSupport(author = "Jing", order = 3)
    @GetMapping("/stats")
    public R<OperLogStats> stats() {
        return R.ok(service.stats());
    }

    @WebLog(description = "批量删除操作日志")
    @OperLog(module = "操作日志", title = "批量删除操作日志", type = OperType.DELETE)
    @Operation(summary = "批量删除操作日志")
    @ApiOperationSupport(author = "Jing", order = 4)
    @DeleteMapping("/info")
    public R<Boolean> delete(@RequestBody List<Long> ids) {
        boolean removed = service.delete(ids);
        return removed ? R.ok(true) : R.fail(500, "删除失败");
    }

}
