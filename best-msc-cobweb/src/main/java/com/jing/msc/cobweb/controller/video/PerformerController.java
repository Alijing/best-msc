package com.jing.msc.cobweb.controller.video;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.github.xiaoymin.knife4j.annotations.ApiSupport;
import com.jing.common.core.base.R;
import com.jing.common.log.aspect.WebLog;
import com.jing.common.log.oper.annotation.OperLog;
import com.jing.common.log.oper.annotation.OperType;
import com.jing.msc.cobweb.common.PageResult;
import com.jing.msc.cobweb.entity.video.VideoPerformer;
import com.jing.msc.cobweb.service.video.VideoPerformerService;
import com.jing.msc.cobweb.vo.sys.DictNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * @author : jing 
 * @since : 2026/4/9 9:35
 */
@RestController
@ApiSupport(order = 20)
@Tag(name = "演员相关接口", description = "演员相关接口描述")
@RequestMapping("video/performer")
public class PerformerController {

    private final Logger logger = LoggerFactory.getLogger(PerformerController.class);

    @Resource(name = "videoPerformerService")
    private VideoPerformerService service;

    @WebLog(description = "查询演员列表")
    @OperLog(module = "演员", title = "查询演员列表", type = OperType.QUERY)
    @Operation(summary = "查询演员列表")
    @ApiOperationSupport(author = "Jing", order = 1)
    @GetMapping("/info")
    public R<PageResult<VideoPerformer>> performers(@RequestParam(value = "name", required = false) String name,
                                                   @RequestParam(value = "pageIndex") Integer current,
                                                   @RequestParam(value = "pageSize") Integer size) {
        IPage<VideoPerformer> iPage = service.performers(name, current, size);
        return R.ok(PageResult.of(iPage));
    }

    @WebLog(description = "新增演员信息")
    @OperLog(module = "演员", title = "新增演员信息", type = OperType.INSERT)
    @Operation(summary = "新增演员信息")
    @ApiOperationSupport(author = "Jing", order = 2)
    @PostMapping("/info")
    public R<Boolean> add(@RequestBody VideoPerformer para) {
        return R.ok(service.save(para));
    }

    @WebLog(description = "修改演员信息")
    @OperLog(module = "演员", title = "修改演员信息", type = OperType.UPDATE)
    @Operation(summary = "修改演员信息")
    @ApiOperationSupport(author = "Jing", order = 3)
    @PutMapping("/info")
    public R<Boolean> edit(@RequestBody VideoPerformer para) {
        return R.ok(service.updateById(para));
    }

    @WebLog(description = "查询演员信息详情")
    @OperLog(module = "演员", title = "查询演员信息详情", type = OperType.QUERY)
    @Operation(summary = "查询演员信息详情")
    @ApiOperationSupport(author = "Jing", order = 4)
    @GetMapping("/info/{id}")
    public R<VideoPerformer> get(@PathVariable Long id) {
        return R.ok(service.getById(id));
    }


    @WebLog(description = "删除演员信息")
    @OperLog(module = "演员", title = "删除演员信息", type = OperType.DELETE)
    @Operation(summary = "删除演员信息")
    @ApiOperationSupport(author = "Jing", order = 5)
    @DeleteMapping("/info")
    public R<Boolean> delete(@RequestBody List<Long> ids) {
        return R.ok(service.removeBatchByIds(ids));
    }

    @WebLog(description = "校验 演员 是否唯一")
    @OperLog(module = "演员", title = "校验演员是否唯一", type = OperType.QUERY)
    @Operation(summary = "校验 演员 是否唯一")
    @ApiOperationSupport(author = "Jing", order = 6)
    @GetMapping("/name/valid")
    public R<Boolean> numberValid(@RequestParam(value = "excludeId", required = false) Long excludeId, @RequestParam(value = "name") String name) {
        boolean unique = service.nameValid(excludeId, name);
        return unique ? R.ok(true) : R.fail(400, "该演员【" + name + "】已存在");
    }

    @WebLog(description = "获取演员字典")
    @OperLog(module = "演员", title = "获取演员字典", type = OperType.QUERY)
    @Operation(summary = "获取演员字典")
    @ApiOperationSupport(author = "Jing", order = 7)
    @GetMapping("/dict")
    public R<List<DictNode>> dicts(@RequestParam(value = "name", required = false) String name) {
        return R.ok(service.dicts(name));
    }

}
