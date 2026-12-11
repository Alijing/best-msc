package com.jing.msc.cobweb.service.sys.support;

import cn.hutool.core.bean.BeanUtil;
import com.jing.msc.cobweb.entity.sys.MenuName;
import com.jing.msc.cobweb.enums.sys.MenuTypeEnum;
import com.jing.msc.cobweb.vo.sys.*;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 菜单树 / 路由组装（无状态）
 */
@Component
public class MenuTreeAssembler {

    public List<MenuNode> buildMenuTree(List<MenuNode> menus, Long parentId) {
        if (CollectionUtils.isEmpty(menus)) {
            return Collections.emptyList();
        }

        if (Objects.isNull(parentId) || Objects.equals(parentId, 0L)) {
            parentId = 0L;
            MenuNode virtualRoot = new MenuNode();
            virtualRoot.setId(0L);
            virtualRoot.setName("虚拟根节点");
            virtualRoot.setPath("/");
            virtualRoot.setType(MenuTypeEnum.DIRECTORY.getValue());
            menus.add(virtualRoot);
        }

        Map<Long, MenuNode> treeMap = new HashMap<>();
        for (MenuNode mp : menus) {
            treeMap.put(mp.getId(), mp);
        }

        for (MenuNode mp : menus) {
            Long pid = mp.getParentId();
            if (pid == null) {
                continue;
            }
            MenuNode parent = treeMap.get(pid);
            if (parent == null) {
                continue;
            }
            List<MenuNode> children = parent.getChildren();
            if (children == null) {
                children = new ArrayList<>();
                parent.setChildren(children);
            }
            children.add(mp);
        }

        MenuNode root = treeMap.get(parentId);
        if (root != null && root.getChildren() != null) {
            return root.getChildren();
        }
        return null;
    }

    public List<MenuSimpleInfo> simpleMenuInfoTree(long parentId, List<MenuSimpleInfo> menuItems) {
        if (CollectionUtils.isEmpty(menuItems)) {
            return Collections.emptyList();
        }
        List<MenuSimpleInfo> children = new ArrayList<>();
        for (MenuSimpleInfo item : menuItems) {
            if (!Objects.equals(item.getParentId(), parentId)) {
                continue;
            }
            item.setChildren(simpleMenuInfoTree(item.getId(), menuItems));
            children.add(item);
        }
        return children;
    }

    public List<CascaderDictItem> buildCascaderDictItem(long parentId, List<MenuSimpleInfo> menuItems) {
        if (CollectionUtils.isEmpty(menuItems)) {
            return Collections.emptyList();
        }
        List<CascaderDictItem> dictItems = new ArrayList<>();
        for (MenuSimpleInfo item : menuItems) {
            if (!Objects.equals(item.getParentId(), parentId)) {
                continue;
            }
            CascaderDictItem dict = new CascaderDictItem();
            BeanUtil.copyProperties(item, dict);
            dict.setChildren(buildCascaderDictItem(item.getId(), menuItems));
            dictItems.add(dict);
        }
        return dictItems;
    }

    /**
     * 将有权限的菜单及其全部祖先节点拼成扁平列表，供后续建树。
     */
    public List<MenuItem> buildTreeAllNode(List<Long> curMenuIds,
                                           List<MenuItem> allMenus,
                                           List<RoleMenuPerm> roleMenuPerms,
                                           Boolean withPermission) {
        if (CollectionUtils.isEmpty(allMenus) || CollectionUtils.isEmpty(curMenuIds)) {
            return Collections.emptyList();
        }
        List<Long> remain = new ArrayList<>(curMenuIds);
        List<RoleMenuPerm> perms = roleMenuPerms == null ? new ArrayList<>() : new ArrayList<>(roleMenuPerms);
        List<MenuItem> tar = new ArrayList<>();
        for (MenuItem it : allMenus) {
            if (CollectionUtils.isEmpty(remain)) {
                break;
            }
            if (!remain.contains(it.getId())) {
                continue;
            }
            remain.remove(it.getId());
            if (Boolean.TRUE.equals(withPermission)) {
                // withPermission 时 permission 表示角色已授权操作，覆盖菜单定义的可配置清单
                it.setPermission(findGrantedPermission(it.getId(), perms));
            }
            tar.add(it);
            List<MenuItem> parents = findParent(it.getParentId(), allMenus);
            if (CollectionUtils.isEmpty(parents)) {
                continue;
            }
            if (Boolean.TRUE.equals(withPermission)) {
                for (MenuItem pt : parents) {
                    pt.setPermission(findGrantedPermission(pt.getId(), perms));
                }
            }
            tar.addAll(parents);
        }
        return tar.stream().distinct().collect(Collectors.toList());
    }

    public List<RouteRecord> buildRoute(Long parentId,
                                        List<MenuItem> menuItems,
                                        Function<Long, List<MenuName>> i18nLoader) {
        if (CollectionUtils.isEmpty(menuItems)) {
            return Collections.emptyList();
        }
        List<RouteRecord> routes = new ArrayList<>();
        for (MenuItem item : menuItems) {
            if (!Objects.equals(item.getParentId(), parentId)) {
                continue;
            }
            RouteRecord routeRecord = new RouteRecord();
            BeanUtil.copyProperties(item, routeRecord);
            RouteMetaCustom meta = new RouteMetaCustom();
            BeanUtil.copyProperties(item, meta);
            routeRecord.setMeta(meta);
            List<RouteRecord> children = buildRoute(item.getId(), menuItems, i18nLoader);
            children.sort(Comparator.comparing(RouteRecord::getSort));
            routeRecord.setChildren(children);
            if (i18nLoader != null) {
                routeRecord.setI18ns(i18nLoader.apply(item.getId()));
            }
            routes.add(routeRecord);
        }
        routes.sort(Comparator.comparing(RouteRecord::getSort));
        return routes;
    }

    public List<MenuItem> findParent(Long parentId, List<MenuItem> menuItems) {
        List<MenuItem> tar = new ArrayList<>();
        for (MenuItem it : menuItems) {
            if (!Objects.equals(it.getId(), parentId)) {
                continue;
            }
            tar.add(it);
            tar.addAll(findParent(it.getParentId(), menuItems));
        }
        return tar;
    }

    /**
     * 从角色授权列表取出指定菜单的已授权操作；命中后移除，避免重复匹配
     */
    public List<String> findGrantedPermission(long menuId, List<RoleMenuPerm> roleMenuPerms) {
        if (CollectionUtils.isEmpty(roleMenuPerms)) {
            return null;
        }
        Iterator<RoleMenuPerm> iterator = roleMenuPerms.iterator();
        while (iterator.hasNext()) {
            RoleMenuPerm next = iterator.next();
            if (Objects.equals(next.getMenuId(), menuId)) {
                List<String> permission = next.getPermission();
                iterator.remove();
                if (CollectionUtils.isEmpty(permission)) {
                    return null;
                }
                return new ArrayList<>(permission);
            }
        }
        return null;
    }
}
