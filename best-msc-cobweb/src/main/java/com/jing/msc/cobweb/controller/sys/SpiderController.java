package com.jing.msc.cobweb.controller.sys;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.github.xiaoymin.knife4j.annotations.ApiSupport;
import com.jing.common.core.base.R;
import com.jing.common.log.aspect.WebLog;
import com.jing.common.log.oper.annotation.OperLog;
import com.jing.common.log.oper.annotation.OperType;
import com.jing.msc.cobweb.common.PageResult;
import com.jing.msc.cobweb.service.sys.SpiderService;
import com.jing.msc.cobweb.vo.sys.SpiderInfo;
import com.jing.msc.cobweb.vo.sys.SpiderQueryParam;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * @author : jing
 * @since : 2024/11/18 15:09
 */
@RestController
@ApiSupport(order = 2)
@Tag(name = "用户信息接口", description = "用户信息相关接口描述")
@RequestMapping("/sys/spider")
public class SpiderController {

    @Resource(name = "spiderService")
    private SpiderService service;

    @WebLog(description = "分页查询用户信息")
    @OperLog(module = "用户", title = "分页查询用户信息", type = OperType.QUERY)
    @Operation(summary = "分页查询用户信息")
    @ApiOperationSupport(author = "Jing", order = 1)
    @GetMapping("/list")
    public R<PageResult<SpiderInfo>> list(@ModelAttribute SpiderQueryParam query) {
        IPage<SpiderInfo> pages = service.list(query);
        if (pages.getRecords() == null || pages.getRecords().isEmpty()) {
            return R.ok(PageResult.empty());
        }
        return R.ok(PageResult.of(pages));
    }

    @WebLog(description = "新增用户信息")
    @OperLog(module = "用户", title = "新增用户信息", type = OperType.INSERT)
    @Operation(summary = "新增用户信息")
    @ApiOperationSupport(author = "Jing", order = 2)
    @PostMapping("/info")
    public R<Boolean> add(@RequestBody SpiderInfo target) {
        boolean update = service.spiderSaveOrUpdate(target);
        return update ? R.ok(true) : R.fail(500, "更新失败");
    }

    @WebLog(description = "修改用户信息")
    @OperLog(module = "用户", title = "修改用户信息", type = OperType.UPDATE)
    @Operation(summary = "修改用户信息")
    @ApiOperationSupport(author = "Jing", order = 3)
    @PutMapping("/info")
    public R<Boolean> edit(@RequestBody SpiderInfo target) {
        boolean update = service.spiderSaveOrUpdate(target);
        return update ? R.ok(true) : R.fail(500, "更新失败");
    }

    @WebLog(description = "删除用户")
    @OperLog(module = "用户", title = "删除用户", type = OperType.DELETE)
    @Operation(summary = "删除用户")
    @ApiOperationSupport(author = "Jing", order = 4)
    @DeleteMapping("/info")
    public R<Boolean> delete(@RequestParam(value = "ids") List<Long> ids) {
        boolean delete = service.delete(ids);
        return delete ? R.ok(true) : R.fail(500, "删除失败");
    }

}
