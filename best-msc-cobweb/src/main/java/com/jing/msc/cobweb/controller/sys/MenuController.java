package com.jing.msc.cobweb.controller.sys;


import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.github.xiaoymin.knife4j.annotations.ApiSupport;
import com.jing.common.core.base.R;
import com.jing.common.log.aspect.WebLog;
import com.jing.common.log.oper.annotation.OperLog;
import com.jing.common.log.oper.annotation.OperType;
import com.jing.msc.cobweb.service.sys.MenuQueryService;
import com.jing.msc.cobweb.service.sys.MenuService;
import com.jing.msc.cobweb.vo.sys.MenuUpdate;
import com.jing.msc.cobweb.vo.sys.PathCheckResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 系统权限信息表 前端控制器
 * </p>
 *
 * @author : jing
 * @since : 2024-07-04 16:04:54
 */
@RestController
@ApiSupport(order = 3)
@Tag(name = "菜单相关接口", description = "菜单相关接口描述")
@RequestMapping("/sys/menu")
public class MenuController {

    @Resource(name = "menuService")
    private MenuService service;

    @Resource(name = "menuQueryService")
    private MenuQueryService queryService;

    @WebLog(description = "查询所有菜单信息")
    @OperLog(module = "菜单", title = "查询所有菜单信息", type = OperType.QUERY)
    @Operation(summary = "查询所有菜单信息")
    @ApiOperationSupport(author = "Jing", order = 5)
    @GetMapping("/info/tree")
    public R tree() {
        return R.ok(service.menuTree());
    }

    @WebLog(description = "查询菜单详情")
    @OperLog(module = "菜单", title = "查询菜单详情", type = OperType.QUERY)
    @Operation(summary = "查询菜单详情")
    @ApiOperationSupport(author = "Jing", order = 4)
    @GetMapping("/info/{id}")
    public R get(@PathVariable Long id) {
        return R.ok(service.detail(id));
    }

    @WebLog(description = "新增菜单")
    @OperLog(module = "菜单", title = "新增菜单", type = OperType.INSERT)
    @Operation(summary = "新增菜单")
    @ApiOperationSupport(author = "Jing", order = 1)
    @PostMapping("/info")
    public R add(@RequestBody MenuUpdate menu) {
        return R.ok(service.addMenu(menu));
    }

    @WebLog(description = "编辑菜单")
    @OperLog(module = "菜单", title = "编辑菜单", type = OperType.UPDATE)
    @Operation(summary = "编辑菜单")
    @ApiOperationSupport(author = "Jing", order = 2)
    @PutMapping("/info")
    public R edit(@RequestBody MenuUpdate menu) {
        return R.ok(service.editMenu(menu));
    }

    @WebLog(description = "删除菜单")
    @OperLog(module = "菜单", title = "删除菜单", type = OperType.DELETE)
    @Operation(summary = "删除菜单")
    @ApiOperationSupport(author = "Jing", order = 3)
    @DeleteMapping("/info")
    public R delete(@RequestBody List<Long> ids) {
        return R.ok(service.deleteMenu(ids));
    }

    @WebLog(description = "校验菜单路径是否唯一")
    @OperLog(module = "菜单", title = "校验菜单路径是否唯一", type = OperType.QUERY)
    @Operation(summary = "校验菜单路径是否唯一")
    @ApiOperationSupport(author = "Jing", order = 8)
    @GetMapping("/path/check")
    public R<PathCheckResult> checkPath(@RequestParam("path") String path,
                                        @RequestParam(value = "excludeId", required = false) Long excludeId) {
        PathCheckResult result = service.checkPathAvailable(path, excludeId);
        return R.ok(result.usable() ? "路径可用" : result.message(), result);
    }

    @WebLog(description = "获取当前用户的菜单")
    @OperLog(module = "菜单", title = "获取当前用户的菜单", type = OperType.QUERY)
    @Operation(summary = "获取当前用户的菜单")
    @ApiOperationSupport(author = "Jing", order = 4)
    @GetMapping("/current/user")
    public R currentUserMenu() {
        return R.ok(queryService.currentUserMenu());
    }

    @WebLog(description = "查询所有菜单简单信息")
    @OperLog(module = "菜单", title = "查询所有菜单简单信息", type = OperType.QUERY)
    @Operation(summary = "查询所有菜单简单信息")
    @ApiOperationSupport(author = "Jing", order = 6)
    @GetMapping("/info/simple")
    public R simpleList(@RequestParam(value = "all", required = false) boolean all,
                       @RequestParam(value = "current", required = false) boolean current,
                       @RequestParam(value = "permission", required = false) boolean permission) {
        return R.ok(queryService.simpleInfo(all, current, permission));
    }

    @WebLog(description = "查询当前登录人菜单权限")
    @OperLog(module = "菜单", title = "查询当前登录人菜单权限", type = OperType.QUERY)
    @Operation(summary = "查询当前登录人菜单权限")
    @ApiOperationSupport(author = "Jing", order = 7)
    @GetMapping("/current/permission")
    public R currentPermission() {
        return R.ok(queryService.currentPermission());
    }

}
