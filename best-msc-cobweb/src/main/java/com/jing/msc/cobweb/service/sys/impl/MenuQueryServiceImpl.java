package com.jing.msc.cobweb.service.sys.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.jing.common.core.enums.ResultEnum;
import com.jing.common.core.exception.BizException;
import com.jing.msc.cobweb.entity.sys.Menu;
import com.jing.msc.cobweb.entity.sys.MenuName;
import com.jing.msc.cobweb.mapper.sys.MenuMapper;
import com.jing.msc.cobweb.service.sys.MenuQueryService;
import com.jing.msc.cobweb.service.sys.support.MenuTreeAssembler;
import com.jing.msc.cobweb.util.UserUtil;
import com.jing.msc.cobweb.vo.sys.CascaderDictItem;
import com.jing.msc.cobweb.vo.sys.MenuItem;
import com.jing.msc.cobweb.vo.sys.MenuNode;
import com.jing.msc.cobweb.vo.sys.MenuSimpleInfo;
import com.jing.msc.cobweb.vo.sys.RoleMenuPerm;
import com.jing.msc.cobweb.vo.sys.RouteRecord;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 菜单只读查询实现
 */
@Service("menuQueryService")
public class MenuQueryServiceImpl implements MenuQueryService {

    private final MenuMapper menuMapper;
    private final MenuTreeAssembler treeAssembler;

    public MenuQueryServiceImpl(MenuMapper menuMapper, MenuTreeAssembler treeAssembler) {
        this.menuMapper = menuMapper;
        this.treeAssembler = treeAssembler;
    }

    @Override
    public List<MenuNode> buildMenuTree(List<MenuNode> menus, Long parentId) {
        return treeAssembler.buildMenuTree(menus, parentId);
    }

    @Override
    public List<CascaderDictItem> simpleInfo(boolean all, boolean current, boolean permission) {
        if (-1 == UserUtil.getUserId()) {
            List<MenuSimpleInfo> menuItems = menuMapper.selectSimpleInfo(UserUtil.getI18n().getValue());
            if (CollectionUtils.isEmpty(menuItems)) {
                return Collections.emptyList();
            }
            return treeAssembler.buildCascaderDictItem(0L, menuItems);
        }

        if (current) {
            List<String> role = UserUtil.getRole();
            if (CollectionUtils.isEmpty(role)) {
                throw new BizException(ResultEnum.ROLE_NOT_SET);
            }

            List<Long> curMenuIds = menuIdsByRole(null, role);
            if (CollectionUtils.isEmpty(curMenuIds)) {
                return Collections.emptyList();
            }

            List<MenuItem> menuItems = loadAuthorizedMenuItems(curMenuIds, null, role, permission);
            if (CollectionUtils.isEmpty(menuItems)) {
                return Collections.emptyList();
            }

            List<MenuSimpleInfo> distinct = new ArrayList<>();
            for (MenuItem item : menuItems) {
                MenuSimpleInfo msi = new MenuSimpleInfo();
                BeanUtil.copyProperties(item, msi);
                distinct.add(msi);
            }
            return treeAssembler.buildCascaderDictItem(0L, distinct);
        }

        return Collections.emptyList();
    }

    @Override
    public List<RouteRecord> currentUserMenu() {
        if (-1 == UserUtil.getUserId()) {
            List<MenuItem> menuItems = menuMapper.selectMenuInfo(UserUtil.getI18n().getValue());
            Map<Long, List<MenuName>> i18nMap = loadI18nByMenuIds(menuItems);
            return treeAssembler.buildRoute(0L, menuItems,
                    id -> i18nMap.getOrDefault(id, Collections.emptyList()));
        }

        List<String> roleCodes = new ArrayList<>(UserUtil.getRole());
        List<Long> curMenuIds = menuIdsByRole(null, roleCodes);
        if (CollectionUtils.isEmpty(curMenuIds)) {
            return Collections.emptyList();
        }

        List<MenuItem> tarNodes = loadAuthorizedMenuItems(curMenuIds, null, null, null);
        if (CollectionUtils.isEmpty(tarNodes)) {
            return Collections.emptyList();
        }
        Map<Long, List<MenuName>> i18nMap = loadI18nByMenuIds(tarNodes);
        return treeAssembler.buildRoute(0L, tarNodes,
                id -> i18nMap.getOrDefault(id, Collections.emptyList()));
    }

    /**
     * 批量加载菜单 i18n，消除 buildRoute 逐节点查询
     */
    private Map<Long, List<MenuName>> loadI18nByMenuIds(List<MenuItem> menuItems) {
        if (CollectionUtils.isEmpty(menuItems)) {
            return Collections.emptyMap();
        }
        List<Long> ids = menuItems.stream()
                .map(MenuItem::getId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        List<MenuName> names = menuMapper.selectMenuNamesByMenuIds(ids);
        if (CollectionUtils.isEmpty(names)) {
            return Collections.emptyMap();
        }
        return names.stream().collect(Collectors.groupingBy(MenuName::getMenuId));
    }

    @Override
    public List<RoleMenuPerm> currentPermission() {
        if (-1 == UserUtil.getUserId()) {
            QueryWrapper<Menu> wrapper = new QueryWrapper<>();
            wrapper.select("id", "permission");
            wrapper.eq("status", 1);
            List<Menu> menus = menuMapper.selectList(wrapper);
            if (CollectionUtils.isEmpty(menus)) {
                return Collections.emptyList();
            }
            List<RoleMenuPerm> roleMenuPerms = new ArrayList<>();
            for (Menu menu : menus) {
                // 超管按菜单已声明的可配置按钮授权
                List<String> available = CollectionUtils.isEmpty(menu.getPermission())
                        ? new ArrayList<>()
                        : new ArrayList<>(menu.getPermission());
                roleMenuPerms.add(new RoleMenuPerm(null, menu.getId(), available));
            }
            return roleMenuPerms;
        }

        List<String> role = UserUtil.getRole();
        if (CollectionUtils.isEmpty(role)) {
            return Collections.emptyList();
        }
        List<RoleMenuPerm> permissions = menuMapper.selectPermissionsByRole(null, role, null);
        if (CollectionUtils.isEmpty(permissions)) {
            return Collections.emptyList();
        }
        return permissions;
    }

    @Override
    public List<Long> menuIdsByRole(List<Long> roleId, List<String> roleCode) {
        if (CollectionUtils.isEmpty(roleId) && CollectionUtils.isEmpty(roleCode)) {
            throw new BizException(ResultEnum.PARAM_ERROR);
        }
        List<Long> permissions = menuMapper.menuIdsByRole(roleId, roleCode);
        if (CollectionUtils.isNotEmpty(permissions)) {
            return permissions;
        }
        return Collections.emptyList();
    }

    @Override
    public List<RoleMenuPerm> menuPermsByRole(List<Long> roleId, List<String> roleCode) {
        if (CollectionUtils.isEmpty(roleId) && CollectionUtils.isEmpty(roleCode)) {
            throw new BizException(ResultEnum.PARAM_ERROR);
        }
        List<RoleMenuPerm> permissions = menuMapper.selectPermissionsByRole(roleId, roleCode, null);
        if (CollectionUtils.isEmpty(permissions)) {
            return Collections.emptyList();
        }
        return permissions;
    }

    @Override
    public List<MenuSimpleInfo> menuByRole(List<Long> roleId, List<String> roleCode, Boolean permission) {
        if (CollectionUtils.isEmpty(roleId) && CollectionUtils.isEmpty(roleCode)) {
            throw new BizException(ResultEnum.PARAM_ERROR);
        }

        List<Long> curMenuIds = menuIdsByRole(roleId, roleCode);
        if (CollectionUtils.isEmpty(curMenuIds)) {
            return Collections.emptyList();
        }

        List<MenuItem> menuItems = loadAuthorizedMenuItems(curMenuIds, roleId, roleCode, permission);
        if (CollectionUtils.isEmpty(menuItems)) {
            return Collections.emptyList();
        }

        List<MenuSimpleInfo> menuSimpleInfos = new ArrayList<>();
        for (MenuItem item : menuItems) {
            MenuSimpleInfo msi = new MenuSimpleInfo();
            BeanUtil.copyProperties(item, msi);
            menuSimpleInfos.add(msi);
        }
        return treeAssembler.simpleMenuInfoTree(0L, menuSimpleInfos);
    }

    @Override
    public List<MenuSimpleInfo> allSimpleMenuTree() {
        List<MenuSimpleInfo> menuItems = menuMapper.selectSimpleInfo(UserUtil.getI18n().getValue());
        if (CollectionUtils.isEmpty(menuItems)) {
            return Collections.emptyList();
        }
        return treeAssembler.simpleMenuInfoTree(0L, menuItems);
    }

    private List<MenuItem> loadAuthorizedMenuItems(List<Long> curMenuIds,
                                                   List<Long> roleIds,
                                                   List<String> roleCodes,
                                                   Boolean permission) {
        List<MenuItem> allMenus = menuMapper.selectMenuInfo(UserUtil.getI18n().getValue());
        List<RoleMenuPerm> roleMenuPerms = Collections.emptyList();
        if (Boolean.TRUE.equals(permission)) {
            roleMenuPerms = menuMapper.selectPermissionsByRole(roleIds, roleCodes, null);
        }
        return treeAssembler.buildTreeAllNode(curMenuIds, allMenus, roleMenuPerms, permission);
    }
}
