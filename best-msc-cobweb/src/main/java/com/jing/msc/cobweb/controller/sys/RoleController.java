package com.jing.msc.cobweb.controller.sys;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.github.xiaoymin.knife4j.annotations.ApiSupport;
import com.jing.common.core.base.R;
import com.jing.common.log.aspect.WebLog;
import com.jing.common.log.oper.annotation.OperLog;
import com.jing.common.log.oper.annotation.OperType;
import com.jing.msc.cobweb.common.PageResult;
import com.jing.msc.cobweb.entity.sys.Role;
import com.jing.msc.cobweb.service.sys.RoleService;
import com.jing.msc.cobweb.vo.sys.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 系统角色信息表 前端控制器
 * </p>
 *
 * @author : jing
 * @since : 2024-07-04 16:21:35
 */
@RestController
@ApiSupport(order = 2)
@Tag(name = "角色相关接口", description = "角色相关接口描述")
@RequestMapping("/sys/role")
public class RoleController {

    @Resource(name = "roleService")
    private RoleService service;

    @WebLog(description = "查询角色信息")
    @OperLog(module = "角色", title = "查询角色信息", type = OperType.QUERY)
    @Operation(summary = "查询角色信息")
    @ApiOperationSupport(author = "Jing", order = 1)
    @GetMapping("/info")
    public R<PageResult<Role>> list(@RequestParam(value = "name", required = false) String name,
                                    @RequestParam(value = "pageIndex") Long current,
                                    @RequestParam(value = "pageSize") Long size) {
        Role role = new Role();
        role.setName(name);
        IPage<Role> ret = service.roleList(role, current, size);
        return R.ok(PageResult.of(ret));
    }

    @WebLog(description = "通过角色Id查询角色信息")
    @OperLog(module = "角色", title = "通过角色Id查询角色信息", type = OperType.QUERY)
    @Operation(summary = "通过角色Id查询角色信息")
    @ApiOperationSupport(author = "Jing", order = 1)
    @GetMapping("/info/{id}")
    public R<RoleInfo> list(@PathVariable("id") Long id) {
        Assert.notNull(id, "角色id不能为空");
        RoleInfo ret = service.roleInfo(id);
        return R.ok(ret);
    }

    @WebLog(description = "新增角色信息")
    @OperLog(module = "角色", title = "新增角色信息", type = OperType.INSERT)
    @Operation(summary = "新增角色信息")
    @ApiOperationSupport(author = "Jing", order = 2)
    @PostMapping("/info")
    public R<Long> add(@Valid @RequestBody RoleInfo target) {
        Long roleId = service.saveOrUpdate(target);
        if (Objects.isNull(roleId)) {
            return R.fail(500, "更新失败");
        }
        return R.ok(roleId);
    }

    @WebLog(description = "修改角色信息")
    @OperLog(module = "角色", title = "修改角色信息", type = OperType.UPDATE)
    @Operation(summary = "修改角色信息")
    @ApiOperationSupport(author = "Jing", order = 3)
    @PutMapping("/info")
    public R<Long> edit(@Valid @RequestBody RoleInfo target) {
        Long roleId = service.saveOrUpdate(target);
        if (Objects.isNull(roleId)) {
            return R.fail(500, "更新失败");
        }
        return R.ok(roleId);
    }

    @WebLog(description = "删除角色信息")
    @OperLog(module = "角色", title = "删除角色信息", type = OperType.DELETE)
    @Operation(summary = "删除角色信息")
    @ApiOperationSupport(author = "Jing", order = 4)
    @DeleteMapping("/info")
    public R<Boolean> delete(@RequestBody List<Long> ids) {
        boolean delete = service.delete(ids);
        return delete ? R.ok(true) : R.fail(500, "删除失败");
    }

    @WebLog(description = "校验角色编码是否唯一")
    @OperLog(module = "角色", title = "校验角色编码是否唯一", type = OperType.QUERY)
    @Operation(summary = "校验角色编码是否唯一")
    @ApiOperationSupport(author = "Jing", order = 5)
    @GetMapping("/code/valid")
    public R<Boolean> delete(@RequestParam(value = "id", required = false) Long id, @RequestParam(value = "code") String code) {
        boolean unique = service.codeValid(id, code);
        return unique ? R.ok(true) : R.fail(400, "角色编码【" + code + "】已存在");
    }

    @WebLog(description = "获取角色字典")
    @OperLog(module = "角色", title = "获取角色字典", type = OperType.QUERY)
    @Operation(summary = "获取角色字典")
    @ApiOperationSupport(author = "Jing", order = 7)
    @GetMapping("/dict")
    public R<List<DictNode>> dicts(@RequestParam(value = "name", required = false) String name) {
        return R.ok(service.dicts(name));
    }


    @WebLog(description = "查询角色简单信息")
    @OperLog(module = "角色", title = "查询角色简单信息", type = OperType.QUERY)
    @Operation(summary = "查询角色简单信息")
    @ApiOperationSupport(author = "Jing", order = 1)
    @GetMapping("/simple/list")
    public R<List<Role>> simpleList() {
        List<Role> nodes = service.simpleList();
        if (CollectionUtils.isEmpty(nodes)) {
            return R.ok(new ArrayList<>());
        }
        return R.ok(nodes);
    }

    @WebLog(description = "查询角色菜单权限")
    @OperLog(module = "角色", title = "查询角色菜单权限", type = OperType.QUERY)
    @Operation(summary = "查询角色菜单权限", description = "返回全量菜单树：checked / permissions 回显已授权；availablePermissions 为该菜单可勾选操作（来自菜单配置）")
    @ApiOperationSupport(author = "Jing", order = 8)
    @GetMapping("/menu/ref/{roleId}")
    public R<List<RoleMenuTreeNode>> menuRoleRef(@PathVariable("roleId") Long roleId) {
        Assert.notNull(roleId, "角色id不能为空");
        return R.ok(service.roleMenuPermission(roleId));
    }

    @WebLog(description = "给角色设置菜单及权限")
    @OperLog(module = "角色", title = "给角色设置菜单及权限", type = OperType.UPDATE)
    @Operation(summary = "给角色设置菜单及权限", description = "全量覆盖：req 为空则清空；permissions 为数组，如 [\"query\",\"add\"]，空/null 表示仅菜单可见")
    @ApiOperationSupport(author = "Jing", order = 9)
    @PutMapping("/menu/ref/{roleId}")
    public R<Boolean> assignMenuPermission(@PathVariable("roleId") Long roleId,
                                           @RequestBody(required = false) List<RoleMenuPerm> req) {
        Assert.notNull(roleId, "角色id不能为空");
        boolean ok = service.assignMenuPermission(roleId, req);
        return ok ? R.ok(true) : R.fail(500, "设置菜单权限失败");
    }

}
