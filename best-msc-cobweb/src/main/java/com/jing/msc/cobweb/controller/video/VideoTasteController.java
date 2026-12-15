package com.jing.msc.cobweb.controller.video;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.github.xiaoymin.knife4j.annotations.ApiSupport;
import com.jing.common.core.base.R;
import com.jing.common.log.aspect.WebLog;
import com.jing.common.log.oper.annotation.OperLog;
import com.jing.common.log.oper.annotation.OperType;
import com.jing.msc.cobweb.common.PageResult;
import com.jing.msc.cobweb.controller.book.NovelController;
import com.jing.msc.cobweb.service.video.VideoTasteService;
import com.jing.msc.cobweb.vo.video.VideoTasteQueryRet;
import com.jing.msc.cobweb.vo.video.VideoTasteUpdate;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author : jing
 * @since : 2024-10-25 10:01:03
 */
@RestController
@ApiSupport(order = 20)
@Tag(name = "视频相关接口", description = "视频相关接口描述")
@RequestMapping("video/taste")
public class VideoTasteController {

    private final Logger logger = LoggerFactory.getLogger(NovelController.class);

    @Resource(name = "videoTasteService")
    private VideoTasteService tasteService;

    @WebLog(description = "查询所有 Taste 视频列表")
    @OperLog(module = "视频", title = "查询所有 Taste 视频列表", type = OperType.QUERY)
    @Operation(summary = "查询所有 Taste 视频列表")
    @ApiOperationSupport(author = "Jing", order = 1)
    @GetMapping("/list")
    public R<PageResult<VideoTasteQueryRet>> tastes(@RequestParam(value = "number", required = false) String number,
                                                    @RequestParam(value = "performer", required = false) Long performer,
                                                    @RequestParam(value = "rating", required = false) Integer rating,
                                                    @RequestParam(value = "status", required = false) Integer status,
                                                    @RequestParam(value = "gmtCreate", required = false) List<String> gmtCreate,
                                                    @RequestParam(value = "pageIndex") Integer current,
                                                    @RequestParam(value = "pageSize") Integer size) {
        IPage<VideoTasteQueryRet> iPage = tasteService.tastes(number, performer, rating, status, current, size, gmtCreate);
        return R.ok(PageResult.of(iPage));
    }

    @WebLog(description = "新增 Taste 视频")
    @OperLog(module = "视频", title = "新增 Taste 视频", type = OperType.INSERT)
    @Operation(summary = "新增 Taste 视频")
    @ApiOperationSupport(author = "Jing", order = 2)
    @PostMapping("/info")
    public R<Boolean> add(@RequestBody VideoTasteUpdate para) {
        return R.ok(tasteService.updateInfo(para));
    }

    @WebLog(description = "修改 Taste 视频")
    @OperLog(module = "视频", title = "修改 Taste 视频", type = OperType.UPDATE)
    @Operation(summary = "修改 Taste 视频")
    @ApiOperationSupport(author = "Jing", order = 3)
    @PutMapping("/info")
    public R<Boolean> edit(@RequestBody VideoTasteUpdate para) {
        return R.ok(tasteService.updateInfo(para));
    }

    @WebLog(description = "查询 Taste 视频")
    @OperLog(module = "视频", title = "查询 Taste 视频", type = OperType.QUERY)
    @Operation(summary = "查询 Taste 视频")
    @ApiOperationSupport(author = "Jing", order = 4)
    @GetMapping("/info/{id}")
    public R<VideoTasteUpdate> get(@PathVariable Long id) {
        return R.ok(tasteService.tasteInfo(id));
    }


    @WebLog(description = "删除 Taste 视频")
    @OperLog(module = "视频", title = "删除 Taste 视频", type = OperType.DELETE)
    @Operation(summary = "删除 Taste 视频")
    @ApiOperationSupport(author = "Jing", order = 5)
    @DeleteMapping("/info")
    public R<Boolean> delete(@RequestBody List<Long> ids) {
        return R.ok(tasteService.removeBatchByIds(ids));
    }

    @WebLog(description = "校验 Taste 车牌号 是否唯一")
    @OperLog(module = "视频", title = "校验 Taste 车牌号是否唯一", type = OperType.QUERY)
    @Operation(summary = "校验 Taste 车牌号 是否唯一")
    @ApiOperationSupport(author = "Jing", order = 6)
    @GetMapping("/number/valid")
    public R<Boolean> numberValid(@RequestParam(value = "excludeId", required = false) Long excludeId, @RequestParam(value = "number") String number) {
        boolean unique = tasteService.numberValid(excludeId, number);
        return unique ? R.ok(true) : R.fail(400, "车牌号【" + number + "】已存在");
    }

    @WebLog(description = "获取视频缩略图")
    @OperLog(module = "视频", title = "获取视频缩略图", type = OperType.QUERY)
    @Operation(summary = "获取视频缩略图")
    @ApiOperationSupport(author = "Jing", order = 7)
    @GetMapping("/preview/{id}")
    public R<List<String>> preview(@PathVariable(value = "id") Long id) {
        return R.ok(tasteService.preview(id));
    }

    @WebLog(description = "修改 Taste 视频状态")
    @OperLog(module = "视频", title = "修改 Taste 视频状态", type = OperType.UPDATE)
    @Operation(summary = "修改 Taste 视频状态")
    @ApiOperationSupport(author = "Jing", order = 8)
    @PutMapping("/status/{id}")
    public R<Boolean> updateStatus(@PathVariable(value = "id") Long id) {
        return R.ok(tasteService.updateStatus(id));
    }

}
