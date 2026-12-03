package com.jing.msc.cobweb.controller.book;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.github.xiaoymin.knife4j.annotations.ApiSupport;
import com.jing.common.core.base.R;
import com.jing.common.log.aspect.WebLog;
import com.jing.common.log.oper.annotation.OperLog;
import com.jing.common.log.oper.annotation.OperType;
import com.jing.msc.cobweb.entity.book.Novel;
import com.jing.msc.cobweb.service.book.NovelService;
import com.jing.msc.cobweb.vo.NovelVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author : jing
 * @projectName : magic
 * @packageName : com.jing.magic.controller
 * @date : 2021/11/11 16:48
 * @description :
 */
@RestController
@ApiSupport(order = 21)
@Tag(name = "小说相关接口", description = "小说相关接口描述")
@RequestMapping("novel")
public class NovelController {

    private final Logger logger = LoggerFactory.getLogger(NovelController.class);

    @Autowired
    private NovelService novelService;

    @WebLog(description = "查询所有小说信息")
    @OperLog(module = "小说", title = "查询所有小说信息", type = OperType.QUERY)
    @Operation(summary = "查询所有小说信息")
    @ApiOperationSupport(author = "Jing", order = 1)
    @GetMapping("/list")
    public R novels(@RequestParam(value = "name", required = false) String name,
                    @RequestParam(value = "pageIndex") Integer current,
                    @RequestParam(value = "pageSize") Integer size) {
        NovelVo novelVo = new NovelVo();
        if (null != name) {
            novelVo.setName(name);
        }
        novelVo.setPageIndex(current);
        novelVo.setPageSize(size);
        return novelService.novels(novelVo);
    }

    @WebLog(description = "通过 ID 查询小说信息")
    @OperLog(module = "小说", title = "通过 ID 查询小说信息", type = OperType.QUERY)
    @Operation(summary = "通过 ID 查询小说信息")
    @ApiOperationSupport(author = "Jing", order = 2)
    @GetMapping("info/{novelId}")
    public R novelInfoById(@PathVariable("novelId") Long novelId) {
        return R.ok(novelService.getById(novelId));
    }

    @WebLog(description = "新增小说信息")
    @OperLog(module = "小说", title = "新增小说信息", type = OperType.INSERT)
    @Operation(summary = "新增小说信息")
    @ApiOperationSupport(author = "Jing", order = 2)
    @PostMapping("info")
    public R add(@RequestBody Novel novel) {
        boolean save = novelService.save(novel);
        return save ? R.ok(novel.getId()) : R.fail(500, "新增失败");
    }

    @WebLog(description = "编辑小说信息")
    @OperLog(module = "小说", title = "编辑小说信息", type = OperType.UPDATE)
    @Operation(summary = "编辑小说信息")
    @ApiOperationSupport(author = "Jing", order = 2)
    @PutMapping("info")
    public R edit(@RequestBody Novel novel) {
        boolean save = novelService.updateById(novel);
        return save ? R.ok(novel.getId()) : R.fail(500, "编辑失败");
    }

    @WebLog(description = "批量删除小说信息")
    @OperLog(module = "小说", title = "批量删除小说信息", type = OperType.DELETE)
    @Operation(summary = "批量删除小说信息")
    @ApiOperationSupport(author = "Jing", order = 3)
    @DeleteMapping("info")
    public R batchDelete(@RequestParam(value = "ids") List<Long> ids) {
        return novelService.batchDelete(ids);
    }

    @WebLog(description = "下载小说", logResponse = false)
    @OperLog(module = "小说", title = "下载小说", type = OperType.EXPORT, saveResponse = false)
    @GetMapping("download/{novelId}")
    public void download(@PathVariable("novelId") Long novelId, HttpServletResponse response) {
        novelService.download(novelId, response);
    }

    @WebLog(description = "获取小说字典")
    @OperLog(module = "小说", title = "获取小说字典", type = OperType.QUERY)
    @GetMapping("dict")
    public R<List<Novel>> dict() {
        return R.ok(novelService.list());
    }

}
