package com.jing.msc.cobweb.controller.sys;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jing.common.core.base.BasePageResp;
import com.jing.common.core.base.BaseResp;
import com.jing.common.core.util.StringUtils;
import com.jing.common.log.aspect.WebLog;
import com.jing.msc.cobweb.entity.sys.Dict;
import com.jing.msc.cobweb.entity.sys.DictItem;
import com.jing.msc.cobweb.service.sys.DictItemService;
import com.jing.msc.cobweb.service.sys.DictService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Collections;
import java.util.List;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author : jing
 * @since : 2024-08-21 10:48:22
 */
@RestController
@RequestMapping("/dict")
@Tag(name = "系统字典相关接口", description = "系统字典相关接口描述")
public class DictController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource(name = "dictService")
    private DictService dictService;

    @Resource(name = "dictItemService")
    private DictItemService dictItemService;

    /**
     * 新增字典
     *
     * @param dict 字典信息
     * @return 操作结果
     */
    @WebLog(description = "新增字典")
    @Operation(summary = "新增字典")
    @PostMapping("/info")
    public BaseResp<Long> create(@RequestBody @Valid Dict dict) {
        long orUpdate = dictService.createOrUpdate(dict);
        return BaseResp.ok(orUpdate, "新增成功");
    }

    /**
     * 更新字典
     *
     * @param id   字典ID
     * @param dict 字典信息
     * @return 操作结果
     */
    @WebLog(description = "更新字典")
    @Operation(summary = "更新字典")
    @PutMapping("/info/{id}")
    public BaseResp<Long> update(@PathVariable("id") Long id, @RequestBody Dict dict) {
        dict.setId(id);
        dictService.createOrUpdate(dict);
        return BaseResp.ok(id, "更新成功");
    }

    /**
     * 分页查询字典列表
     *
     * @param current 当前页码
     * @param size    每页条数
     * @param dict    查询条件
     * @return 字典分页列表
     */
    @WebLog(description = "分页查询字典列表")
    @Operation(summary = "分页查询字典列表")
    @PostMapping("/page")
    public BasePageResp<Dict> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestBody(required = false) Dict dict) {
        LambdaQueryWrapper<Dict> queryWrapper = new LambdaQueryWrapper<>();
        if (dict != null) {
            queryWrapper.eq(dict.getType() != null, Dict::getType, dict.getType())
                    .like(StringUtils.isNotBlank(dict.getCode()), Dict::getCode, dict.getCode())
                    .like(StringUtils.isNotBlank(dict.getDesc()), Dict::getDesc, dict.getDesc());
        }
        queryWrapper.eq(Dict::getLogicDel, 0);
        queryWrapper.orderByDesc(Dict::getCreateTime);
        Page<Dict> page = new Page<>(current, size);
        page = dictService.page(page, queryWrapper);
        return BasePageResp.ok(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    /**
     * 批量删除字典
     *
     * @param id 字典ID
     * @return 操作结果
     */
    @WebLog(description = "删除字典")
    @Operation(summary = "删除字典")
    @DeleteMapping("/info/{id}")
    public BaseResp<String> delete(@PathVariable("id") Long id) {
        Assert.notNull(id, "字典ID不能为空");
        dictService.logicDelete(Collections.singletonList(id));
        return BaseResp.ok("删除成功");
    }

    /**
     * 批量删除字典
     *
     * @param ids 字典ID列表
     * @return 操作结果
     */
    @WebLog(description = "批量删除字典")
    @Operation(summary = "批量删除字典")
    @DeleteMapping("/batch")
    public BaseResp<String> batchDelete(@RequestBody List<Long> ids) {
        Assert.notEmpty(ids, "请选择需要删除的数据");
        dictService.logicDelete(ids);
        return BaseResp.ok("删除成功");
    }


    /**
     * 新增字典
     *
     * @param item 字典项信息
     * @return 操作结果
     */
    @WebLog(description = "字典项 - 新增")
    @Operation(summary = "字典项 - 新增")
    @PostMapping("/item")
    public BaseResp<Long> itemCreate(@RequestBody @Valid DictItem item) {
        long orUpdate = dictItemService.createOrUpdate(item);
        return BaseResp.ok(orUpdate, "新增成功");
    }

    /**
     * 更新字典
     *
     * @param id   字典项ID
     * @param item 字典项信息
     * @return 操作结果
     */
    @WebLog(description = "字典项 - 更新")
    @Operation(summary = "字典项 - 更新")
    @PutMapping("/item/{id}")
    public BaseResp<Long> itemUpdate(@PathVariable("id") Long id, @RequestBody DictItem item) {
        item.setId(id);
        dictItemService.createOrUpdate(item);
        return BaseResp.ok(id, "更新成功");
    }


    /**
     * 分页查询字典项列表
     *
     * @param current 当前页码
     * @param size    每页条数
     * @param dict    查询条件
     * @return 字典项分页列表
     */
    @WebLog(description = "字典项列表 - 分页查询")
    @Operation(summary = "字典项列表 - 分页查询")
    @PostMapping("/item/page")
    public BasePageResp<DictItem> itemPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestBody(required = false) DictItem dict) {
        LambdaQueryWrapper<DictItem> queryWrapper = new LambdaQueryWrapper<>();
        if (dict != null) {
            queryWrapper.like(StringUtils.isNotBlank(dict.getVal()), DictItem::getVal, dict.getVal())
                    .like(StringUtils.isNotBlank(dict.getName()), DictItem::getName, dict.getName())
                    .like(StringUtils.isNotBlank(dict.getDesc()), DictItem::getDesc, dict.getDesc());
        }
        queryWrapper.eq(DictItem::getLogicDel, 0);
        queryWrapper.orderByDesc(DictItem::getSort);
        Page<DictItem> page = new Page<>(current, size);
        page = dictItemService.page(page, queryWrapper);
        return BasePageResp.ok(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    /**
     * 删除字典项
     *
     * @param id 字典项ID
     * @return 操作结果
     */
    @WebLog(description = "字典项 - 删除")
    @Operation(summary = "字典项 - 删除")
    @DeleteMapping("/item/{id}")
    public BaseResp<String> itemDelete(@PathVariable("id") Long id) {
        Assert.notNull(id, "字典项ID不能为空");
        dictItemService.logicDelete(Collections.singletonList(id));
        return BaseResp.ok("删除成功");
    }

    /**
     * 批量删除字典项
     *
     * @param ids 字典项ID列表
     * @return 操作结果
     */
    @WebLog(description = "字典项 - 批量删除")
    @Operation(summary = "字典项 - 批量删除")
    @DeleteMapping("/item/batch")
    public BaseResp<String> batchItemDelete(@RequestBody List<Long> ids) {
        Assert.notEmpty(ids, "请选择需要删除的数据");
        dictItemService.logicDelete(ids);
        return BaseResp.ok("删除成功");
    }


}

