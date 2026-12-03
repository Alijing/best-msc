package com.jing.msc.cobweb.controller.sys;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jing.common.core.base.R;
import com.jing.common.core.enums.ResultEnum;
import com.jing.common.core.exception.BizException;
import com.jing.common.core.util.StringUtils;
import com.jing.common.log.aspect.WebLog;
import com.jing.common.log.oper.annotation.OperLog;
import com.jing.common.log.oper.annotation.OperType;
import com.jing.msc.cobweb.common.PageResult;
import com.jing.msc.cobweb.entity.sys.Dict;
import com.jing.msc.cobweb.entity.sys.DictItem;
import com.jing.msc.cobweb.service.sys.DictItemService;
import com.jing.msc.cobweb.service.sys.DictService;
import com.jing.msc.cobweb.vo.sys.DictData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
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
     */
    @WebLog(description = "新增字典")
    @OperLog(module = "字典", title = "新增字典", type = OperType.INSERT)
    @Operation(summary = "新增字典")
    @PostMapping("/info")
    public R<Long> create(@RequestBody @Valid Dict dict) {
        long orUpdate = dictService.createOrUpdate(dict);
        return R.ok("新增成功", orUpdate);
    }

    /**
     * 更新字典
     */
    @WebLog(description = "更新字典")
    @OperLog(module = "字典", title = "更新字典", type = OperType.UPDATE)
    @Operation(summary = "更新字典")
    @PutMapping("/info/{id}")
    public R<Long> update(@PathVariable("id") Long id, @RequestBody Dict dict) {
        dict.setId(id);
        dictService.createOrUpdate(dict);
        return R.ok("更新成功", id);
    }

    /**
     * 分页查询字典列表
     */
    @WebLog(description = "分页查询字典列表")
    @OperLog(module = "字典", title = "分页查询字典列表", type = OperType.QUERY)
    @Operation(summary = "分页查询字典列表")
    @PostMapping("/page")
    public R<PageResult<Dict>> page(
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
        return R.ok(PageResult.of(page));
    }

    /**
     * 删除字典
     */
    @WebLog(description = "删除字典")
    @OperLog(module = "字典", title = "删除字典", type = OperType.DELETE)
    @Operation(summary = "删除字典")
    @DeleteMapping("/info/{id}")
    public R<String> delete(@PathVariable("id") Long id) {
        Assert.notNull(id, "字典ID不能为空");
        dictService.logicDelete(Collections.singletonList(id));
        return R.ok("删除成功");
    }

    /**
     * 批量删除字典
     */
    @WebLog(description = "批量删除字典")
    @OperLog(module = "字典", title = "批量删除字典", type = OperType.DELETE)
    @Operation(summary = "批量删除字典")
    @DeleteMapping("/batch")
    public R<String> batchDelete(@RequestBody List<Long> ids) {
        Assert.notEmpty(ids, "请选择需要删除的数据");
        dictService.logicDelete(ids);
        return R.ok("删除成功");
    }


    /**
     * 新增字典项
     */
    @WebLog(description = "字典项 - 新增")
    @OperLog(module = "字典", title = "字典项-新增", type = OperType.INSERT)
    @Operation(summary = "字典项 - 新增")
    @PostMapping("/item")
    public R<Long> itemCreate(@RequestBody @Valid DictItem item) {
        long orUpdate = dictItemService.createOrUpdate(item);
        return R.ok("新增成功", orUpdate);
    }

    /**
     * 更新字典项
     */
    @WebLog(description = "字典项 - 更新")
    @OperLog(module = "字典", title = "字典项-更新", type = OperType.UPDATE)
    @Operation(summary = "字典项 - 更新")
    @PutMapping("/item/{id}")
    public R<Long> itemUpdate(@PathVariable("id") Long id, @RequestBody DictItem item) {
        item.setId(id);
        dictItemService.createOrUpdate(item);
        return R.ok("更新成功", id);
    }


    /**
     * 分页查询字典项列表
     */
    @WebLog(description = "字典项列表 - 分页查询")
    @OperLog(module = "字典", title = "字典项列表-分页查询", type = OperType.QUERY)
    @Operation(summary = "字典项列表 - 分页查询")
    @PostMapping("/item/page")
    public R<PageResult<DictItem>> itemPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestBody(required = false) DictItem dict) {
        LambdaQueryWrapper<DictItem> queryWrapper = new LambdaQueryWrapper<>();
        if (dict != null) {
            queryWrapper.eq(dict.getDictId() != null, DictItem::getDictId, dict.getDictId())
                    .eq(dict.getParentId() != null, DictItem::getParentId, dict.getParentId())
                    .like(StringUtils.isNotBlank(dict.getVal()), DictItem::getVal, dict.getVal())
                    .like(StringUtils.isNotBlank(dict.getName()), DictItem::getName, dict.getName())
                    .like(StringUtils.isNotBlank(dict.getDesc()), DictItem::getDesc, dict.getDesc());
        }
        queryWrapper.eq(DictItem::getLogicDel, 0);
        queryWrapper.orderByDesc(DictItem::getSort);
        Page<DictItem> page = new Page<>(current, size);
        page = dictItemService.page(page, queryWrapper);
        return R.ok(PageResult.of(page));
    }

    /**
     * 查询字典项树。列表型字典的字典项全部作为根节点返回。
     */
    @WebLog(description = "字典项树")
    @OperLog(module = "字典", title = "字典项树", type = OperType.QUERY)
    @Operation(summary = "字典项树")
    @GetMapping("/item/tree")
    public R<List<DictItem>> itemTree(@RequestParam(value = "dictId", required = false) Long dictId,
                                      @RequestParam(value = "code", required = false) String code) {
        if (dictId == null && StringUtils.isBlank(code)) {
            throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "字典Id或编码不能为空");
        }
        if (dictId != null) {
            return R.ok(dictService.getDictItemTree(dictId));
        }
        return R.ok(dictService.getDictItemTree(code));
    }

    /**
     * 按编码获取字典数据。列表型返回扁平字典项，树形返回嵌套字典项。
     */
    @WebLog(description = "按编码获取字典数据")
    @OperLog(module = "字典", title = "按编码获取字典数据", type = OperType.QUERY)
    @Operation(summary = "按编码获取字典数据")
    @GetMapping("/data/{code}")
    public R<DictData> data(@PathVariable("code") String code) {
        return R.ok(dictService.getDictData(code));
    }

    /**
     * 删除字典项
     */
    @WebLog(description = "字典项 - 删除")
    @OperLog(module = "字典", title = "字典项-删除", type = OperType.DELETE)
    @Operation(summary = "字典项 - 删除")
    @DeleteMapping("/item/{id}")
    public R<String> itemDelete(@PathVariable("id") Long id) {
        Assert.notNull(id, "字典项ID不能为空");
        dictItemService.logicDelete(Collections.singletonList(id));
        return R.ok("删除成功");
    }

    /**
     * 批量删除字典项
     */
    @WebLog(description = "字典项 - 批量删除")
    @OperLog(module = "字典", title = "字典项-批量删除", type = OperType.DELETE)
    @Operation(summary = "字典项 - 批量删除")
    @DeleteMapping("/item/batch")
    public R<String> batchItemDelete(@RequestBody List<Long> ids) {
        Assert.notEmpty(ids, "请选择需要删除的数据");
        dictItemService.logicDelete(ids);
        return R.ok("删除成功");
    }


}
