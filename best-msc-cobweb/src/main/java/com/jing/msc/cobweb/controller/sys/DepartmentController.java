package com.jing.msc.cobweb.controller.sys;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.github.xiaoymin.knife4j.annotations.ApiSupport;
import com.jing.common.core.base.R;
import com.jing.common.log.aspect.WebLog;
import com.jing.common.log.oper.annotation.OperLog;
import com.jing.common.log.oper.annotation.OperType;
import com.jing.msc.cobweb.common.PageResult;
import com.jing.msc.cobweb.entity.sys.Department;
import com.jing.msc.cobweb.service.sys.DepartmentService;
import com.jing.msc.cobweb.vo.sys.DepartmentNode;
import com.jing.msc.cobweb.vo.sys.DepartmentQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author : jing
 * @packageName : com.fullsee.integratedbis.controller
 * @description :
 * @since : 2023-10-16 20:52:26
 */
@RestController
@ApiSupport(order = 3)
@Tag(name = "部门相关接口", description = "部门相关接口描述")
@RequestMapping("/sys/department")
public class DepartmentController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource(name = "departmentService")
    private DepartmentService service;

    @WebLog(description = "查询单位组织信息")
    @OperLog(module = "部门", title = "查询单位组织信息", type = OperType.QUERY)
    @Operation(summary = "查询单位组织信息")
    @ApiOperationSupport(author = "Jing", order = 1)
    @PostMapping("/list")
    public R<PageResult<DepartmentNode>> list(@RequestBody DepartmentQuery query) {
        IPage<DepartmentNode> departments = service.departmentTree(query);
        if (departments.getRecords() == null || departments.getRecords().isEmpty()) {
            return R.ok(PageResult.empty());
        }
        return R.ok(PageResult.of(departments));
    }

    @WebLog(description = "查询单位组织简单信息")
    @OperLog(module = "部门", title = "查询单位组织简单信息", type = OperType.QUERY)
    @Operation(summary = "查询单位组织简单信息")
    @ApiOperationSupport(author = "Jing", order = 1)
    @GetMapping("/simple/list")
    public R<List<DepartmentNode>> simpleList() {
        List<DepartmentNode> departments = service.simpleList();
        if (CollectionUtils.isEmpty(departments)) {
            return R.ok(new ArrayList<>());
        }
        return R.ok(departments);
    }


    @WebLog(description = "新增或编辑单位组织信息")
    @OperLog(module = "部门", title = "新增或编辑单位组织信息", type = OperType.UPDATE)
    @Operation(summary = "新增或编辑单位组织信息")
    @ApiOperationSupport(author = "Jing", order = 1)
    @PostMapping("/update")
    public R<Long> update(@RequestBody Department department) {
        boolean update = service.saveOrUpdate(department);
        if (update) {
            return R.ok(department.getId());
        }
        return R.fail(500, "更新失败");
    }

    @WebLog(description = "删除单位组织信息")
    @OperLog(module = "部门", title = "删除单位组织信息", type = OperType.DELETE)
    @Operation(summary = "删除单位组织信息")
    @ApiOperationSupport(author = "Jing", order = 1)
    @PostMapping("/del")
    public R del(@RequestBody DepartmentQuery query) {
        if (CollectionUtils.isEmpty(query.getIds())) {
            return R.ok();
        }
        service.removeByIds(query.getIds());
        return R.ok();
    }

}
