package com.jing.msc.cobweb.service.sys;

import com.jing.msc.cobweb.vo.sys.CascaderDictItem;
import com.jing.msc.cobweb.vo.sys.MenuNode;
import com.jing.msc.cobweb.vo.sys.MenuSimpleInfo;
import com.jing.msc.cobweb.vo.sys.RoleMenuPerm;
import com.jing.msc.cobweb.vo.sys.RouteRecord;

import java.util.List;

/**
 * 菜单只读查询（登录态路由、角色授权树等）
 */
public interface MenuQueryService {

    /**
     * 构建菜单树（供登录态装配等复用）
     */
    List<MenuNode> buildMenuTree(List<MenuNode> menus, Long parentId);

    /**
     * 级联选择用的简单菜单
     */
    List<CascaderDictItem> simpleInfo(boolean all, boolean current, boolean permission);

    /**
     * 当前用户前端路由菜单
     */
    List<RouteRecord> currentUserMenu();

    /**
     * 当前登录人菜单操作权限
     */
    List<RoleMenuPerm> currentPermission();

    /**
     * 根据角色查询菜单 id
     */
    List<Long> menuIdsByRole(List<Long> roleId, List<String> roleCode);

    /**
     * 根据角色查询菜单权限
     */
    List<RoleMenuPerm> menuPermsByRole(List<Long> roleId, List<String> roleCode);

    /**
     * 根据角色查询菜单简要树
     */
    List<MenuSimpleInfo> menuByRole(List<Long> roleId, List<String> roleCode, Boolean permission);

    /**
     * 全量菜单简要树（配置角色菜单权限用）
     */
    List<MenuSimpleInfo> allSimpleMenuTree();
}
