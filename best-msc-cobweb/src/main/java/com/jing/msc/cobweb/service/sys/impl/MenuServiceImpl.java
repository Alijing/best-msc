package com.jing.msc.cobweb.service.sys.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jing.common.core.enums.ResultEnum;
import com.jing.common.core.exception.CustomException;
import com.jing.common.core.util.JsonUtils;
import com.jing.msc.cobweb.entity.sys.Menu;
import com.jing.msc.cobweb.entity.sys.MenuName;
import com.jing.msc.cobweb.entity.sys.vo.*;
import com.jing.msc.cobweb.enums.sys.I18nEnum;
import com.jing.msc.cobweb.enums.sys.Permission;
import com.jing.msc.cobweb.mapper.sys.MenuMapper;
import com.jing.msc.cobweb.service.sys.MenuService;
import com.jing.msc.cobweb.util.UserUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author : jing
 * @packageName : com.jing.msc.cobweb.service.impl
 * @description :
 * @since : 2023-07-21 17:27:53
 */
@Service(value = "menuService")
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements MenuService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public void initI18n() {
        List<Menu> list = list();
        List<MenuName> names = new ArrayList<>();
        for (Menu it : list) {
            if (StringUtils.isBlank(it.getTitle())) {
                continue;
            }
            MenuName name = new MenuName();
            name.setId(IdWorker.getId());
            name.setMenuId(it.getId());
            name.setI18nId(I18nEnum.zh_CN);
            name.setName(it.getTitle());
            names.add(name);
            MenuName name2 = new MenuName();
            name2.setId(IdWorker.getId());
            name2.setMenuId(it.getId());
            name2.setI18nId(I18nEnum.en_US);
            name2.setName(it.getTitle());
            names.add(name2);
        }
        baseMapper.deleteNameById(list.stream().map(Menu::getId).collect(Collectors.toList()));
        baseMapper.insertMenuName(names);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.NESTED)
    public void initMenu() {
        try (BufferedReader reader = new BufferedReader(new FileReader("D:\\alijing\\my\\code\\BestMSC\\samp.json"))) {
            StringBuilder json = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                json.append(line);
            }
            List<MenuItem> list = JsonUtils.toList(json.toString(), MenuItem.class);
            List<Menu> allMenus = findChildren(list, 0L);
            logger.info("初始化菜单成功，共{}条数据", allMenus.size());
        } catch (IOException e) {
            logger.error("读取文件异常", e);
            throw new CustomException(ResultEnum.UNKNOWN_ERROR);
        }
    }

    private List<Menu> findChildren(List<MenuItem> children, Long parentId) {
        List<Menu> temp = new ArrayList<>();
        for (MenuItem it1 : children) {
            Menu menu = BeanUtil.copyProperties(it1, Menu.class);
            menu.setParentId(parentId);
            menu.setPermKey("test:test:edit");
            boolean saved = save(menu);
            if (!saved) {
                throw new CustomException(ResultEnum.SQL_EXCEPTION);
            }
            temp.add(menu);
            if (Objects.nonNull(it1.getChildren())) {
                temp.addAll(findChildren(it1.getChildren(), menu.getId()));
            }
        }
        return temp;
    }

    // ***********************************************************************************************************

    @Override
    public List<MenuNode> menuTree() {
        List<MenuNode> menuNodes = baseMapper.selectAll(UserUtil.getI18n().getValue());
        return buildMenuTree(menuNodes, 0L);
    }

    @Override
    public MenuUpdate detail(Long id) {
        if (Objects.isNull(id)) {
            throw new CustomException(ResultEnum.PARAM_ERROR);
        }

        // 查询菜单基本信息
        Menu menu = getById(id);
        if (Objects.isNull(menu)) {
            throw new CustomException(ResultEnum.DATA_NOT_EXIST);
        }

        // 转换为 MenuUpdate 对象
        MenuUpdate menuUpdate = BeanUtil.copyProperties(menu, MenuUpdate.class);

        // 查询菜单的国际化名称
        List<MenuName> menuNames = baseMapper.selectMenuName(id);
        if (CollectionUtils.isNotEmpty(menuNames)) {
            List<DictNode> collect = menuNames.stream().map(menuName -> {
                DictNode dictNode = new DictNode();
                dictNode.setId(menuName.getI18nId().getValue().longValue());
                dictNode.setName(menuName.getName());
                return dictNode;
            }).collect(Collectors.toList());
            menuUpdate.setI18ns(collect);
        }

        return menuUpdate;
    }

    @Override
    public List<MenuNode> buildMenuTree(List<MenuNode> menus, Long parentId) {
        if (CollectionUtils.isEmpty(menus)) {
            return Collections.emptyList();
        }

        if (Objects.isNull(parentId) || Objects.equals(parentId, 0L)) {
            parentId = 0L;
            menus.add(new MenuNode(0L, null, "虚拟根节点", "/", null, null));
        }
        //进行数据封装
        Map<Long, MenuNode> treeMap = new HashMap<>();
        for (MenuNode mp : menus) {
            treeMap.put(mp.getId(), mp);
        }

        //遍历设置所有节点的子节点
        for (MenuNode mp : menus) {
            Long pid = mp.getParentId() != null ? mp.getParentId() : null;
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

        List<MenuNode> topMenus = null;
        MenuNode root = treeMap.get(parentId);
        if (root != null && root.getChildren() != null) {
            topMenus = root.getChildren();
        }
        return topMenus;
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.NESTED)
    public boolean addMenu(MenuUpdate menu) {
        Menu insert = BeanUtil.copyProperties(menu, Menu.class);
        String name = menu.getI18ns().stream()
                .filter(dictNode -> Objects.equals(UserUtil.getI18n().getValue(), dictNode.getId().intValue()))
                .findFirst()
                .map(DictNode::getName)
                .orElseThrow(() -> new CustomException(ResultEnum.PARAM_ERROR));
        insert.setName(name);
        boolean update = save(insert);
        if (!update) {
            throw new CustomException(ResultEnum.SQL_EXCEPTION);
        }
        refreshMenuName(menu.getI18ns(), insert.getId());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.NESTED)
    public boolean editMenu(MenuUpdate menu) {
        Menu update = BeanUtil.copyProperties(menu, Menu.class);
        boolean updated = updateById(update);
        if (!updated) {
            throw new CustomException(ResultEnum.SQL_EXCEPTION);
        }
        refreshMenuName(menu.getI18ns(), menu.getId());
        return true;
    }

    @Override
    public List<CascaderDictItem> simpleInfo(boolean all, boolean current, boolean permission) {
        // 如果是超级管理员，则查询所有菜单
        if (-1 == UserUtil.getUserId()) {
            List<MenuSimpleInfo> menuItems = baseMapper.selectSimpleInfo(UserUtil.getI18n().getValue());
            if (CollectionUtils.isEmpty(menuItems)) {
                return Collections.emptyList();
            }
            return buildCascaderDictItem(0L, menuItems);
        }

        if (current) {
            List<String> role = UserUtil.getRole();
            if (CollectionUtils.isEmpty(role)) {
                throw new CustomException(ResultEnum.ROLE_NOT_SET);
            }

            List<Long> curMenuIds = menuIdsByRole(null, role);
            if (CollectionUtils.isEmpty(curMenuIds)) {
                return Collections.emptyList();
            }

            List<MenuItem> menuItems = buildTreeAllNode(curMenuIds, null, role, permission);
            if (CollectionUtils.isEmpty(menuItems)) {
                return Collections.emptyList();
            }

            List<MenuSimpleInfo> distinct = new ArrayList<>();
            for (MenuItem item : menuItems) {
                MenuSimpleInfo msi = new MenuSimpleInfo();
                BeanUtil.copyProperties(item, msi);
                distinct.add(msi);
            }
            return buildCascaderDictItem(0L, distinct);
        }

        return Collections.emptyList();
    }


    @Override
    public List<RouteRecord> currentUserMenu() {
        // 如果是超级管理员，则查询所有菜单
        if (-1 == UserUtil.getUserId()) {
            List<MenuItem> menuItems = baseMapper.selectMenuInfo(UserUtil.getI18n().getValue());
            return buildRoute(0L, menuItems);
        }

        List<String> roleCodes = new ArrayList<>(UserUtil.getRole());
        List<Long> curMenuIds = menuIdsByRole(null, roleCodes);
        if (CollectionUtils.isEmpty(curMenuIds)) {
            return Collections.emptyList();
        }

        List<MenuItem> tarNodes = buildTreeAllNode(curMenuIds, null, null, null);
        if (CollectionUtils.isEmpty(tarNodes)) {
            return Collections.emptyList();
        }
        return buildRoute(0L, tarNodes);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.NESTED)
    public boolean deleteMenu(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            throw new CustomException(ResultEnum.PARAM_ERROR);
        }
        return removeByIds(ids);
    }

    @Override
    public List<RoleMenuPerm> currentPermission() {
        if (-1 == UserUtil.getUserId()) {
            QueryWrapper<Menu> wrapper = new QueryWrapper<>();
            wrapper.select("id");
            wrapper.eq("status", 0);
            List<Menu> menus = list(wrapper);
            if (CollectionUtils.isEmpty(menus)) {
                return Collections.emptyList();
            }
            List<RoleMenuPerm> roleMenuPerms = new ArrayList<>();
            Permission[] values = Permission.values();
            StringJoiner joiner = new StringJoiner(",");
            for (Permission value : values) {
                joiner.add(value.getValue());
            }
            for (Menu menu : menus) {
                roleMenuPerms.add(new RoleMenuPerm(null, menu.getId(), joiner.toString()));
            }
            return roleMenuPerms;
        }

        List<String> role = UserUtil.getRole();
        if (CollectionUtils.isEmpty(role)) {
            return Collections.emptyList();
        }
        List<RoleMenuPerm> permissions = baseMapper.selectPermissionsByRole(null, role, null);
        if (CollectionUtils.isEmpty(permissions)) {
            return Collections.emptyList();
        }
        return permissions;
    }

    @Override
    public List<Long> menuIdsByRole(List<Long> roleId, List<String> roleCode) {
        if (CollectionUtils.isEmpty(roleId) && CollectionUtils.isEmpty(roleCode)) {
            throw new CustomException(ResultEnum.PARAM_ERROR);
        }
        List<Long> permissions = baseMapper.menuIdsByRole(roleId, roleCode);
        if (CollectionUtils.isNotEmpty(permissions)) {
            return permissions;
        }
        return Collections.emptyList();
    }

    @Override
    public List<RoleMenuPerm> menuPermsByRole(List<Long> roleId, List<String> roleCode) {
        if (CollectionUtils.isEmpty(roleId) && CollectionUtils.isEmpty(roleCode)) {
            throw new CustomException(ResultEnum.PARAM_ERROR);
        }
        List<RoleMenuPerm> permissions = baseMapper.selectPermissionsByRole(roleId, roleCode, null);
        if (CollectionUtils.isEmpty(permissions)) {
            return Collections.emptyList();
        }
        return permissions;
    }

    @Override
    public List<MenuSimpleInfo> menuByRole(List<Long> roleId, List<String> roleCode, Boolean permission) {
        if (CollectionUtils.isEmpty(roleId) && CollectionUtils.isEmpty(roleCode)) {
            throw new CustomException(ResultEnum.PARAM_ERROR);
        }

        List<Long> curMenuIds = menuIdsByRole(roleId, roleCode);
        if (CollectionUtils.isEmpty(curMenuIds)) {
            return Collections.emptyList();
        }

        List<MenuItem> menuItems = buildTreeAllNode(curMenuIds, roleId, roleCode, permission);
        if (CollectionUtils.isEmpty(menuItems)) {
            return Collections.emptyList();
        }

        List<MenuSimpleInfo> menuSimpleInfos = new ArrayList<>();
        for (MenuItem item : menuItems) {
            MenuSimpleInfo msi = new MenuSimpleInfo();
            BeanUtil.copyProperties(item, msi);
            menuSimpleInfos.add(msi);
        }
        return simpleMenuInfoTree(0L, menuSimpleInfos);
    }

    private List<CascaderDictItem> buildCascaderDictItem(long parentId, List<MenuSimpleInfo> menuItems) {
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
     * 查询 当前角色有权限的菜单 并查询其所有上级菜单，以便构建菜单树
     *
     * @param roleIds    角色id
     * @param roleCodes  角色编码
     * @param permission 是否查询权限
     * @return {@link List }<{@link MenuItem }>
     */
    private List<MenuItem> buildTreeAllNode(List<Long> curMenuIds, List<Long> roleIds, List<String> roleCodes, Boolean permission) {
        List<MenuItem> menuItems = baseMapper.selectMenuInfo(UserUtil.getI18n().getValue());
        if (CollectionUtils.isEmpty(menuItems)) {
            return Collections.emptyList();
        }

        List<RoleMenuPerm> roleMenuPerms = new ArrayList<>();
        if (Objects.nonNull(permission) && permission) {
            roleMenuPerms = baseMapper.selectPermissionsByRole(roleIds, roleCodes, null);
        }

        List<MenuItem> tar = new ArrayList<>();
        for (MenuItem it : menuItems) {
            if (CollectionUtils.isEmpty(curMenuIds)) {
                break;
            }
            if (!curMenuIds.contains(it.getId())) {
                continue;
            }
            curMenuIds.remove(it.getId());

            if (Objects.nonNull(permission) && permission) {
                it.setPermission(findPermission(it.getId(), roleMenuPerms));
            }

            tar.add(it);
            List<MenuItem> parent = findParent(it.getParentId(), menuItems);
            if (CollectionUtils.isEmpty(parent)) {
                continue;
            }

            if (Objects.nonNull(permission) && permission) {
                for (MenuItem pt : parent) {
                    pt.setPermission(findPermission(pt.getId(), roleMenuPerms));
                }
            }

            tar.addAll(parent);
        }
        return tar.stream().distinct().collect(Collectors.toList());
    }

    private List<MenuItem> findParent(Long parentId, List<MenuItem> menuItems) {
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

    private void refreshMenuName(List<DictNode> i18ns, long menuId) {
        if (CollectionUtils.isEmpty(i18ns)) {
            return;
        }
        List<MenuName> collect = i18ns.stream()
                .map(it -> new MenuName(IdWorker.getId(), menuId, I18nEnum.getByValue(Math.toIntExact(it.getId())), it.getName()))
                .collect(Collectors.toList());
        baseMapper.deleteNameById(Collections.singletonList(menuId));
        baseMapper.insertMenuName(collect);
    }

    private String findPermission(long menuId, List<RoleMenuPerm> roleMenuPerms) {
        if (CollectionUtils.isEmpty(roleMenuPerms)) {
            return null;
        }
        Iterator<RoleMenuPerm> iterator = roleMenuPerms.iterator();
        while (iterator.hasNext()) {
            RoleMenuPerm next = iterator.next();
            if (Objects.equals(next.getMenuId(), menuId)) {
                String permission = next.getPermission();
                iterator.remove();
                return permission;
            }
        }
        return null;
    }

    private List<MenuSimpleInfo> simpleMenuInfoTree(long parentId, List<MenuSimpleInfo> menuItems) {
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

    private List<RouteRecord> buildRoute(Long parentId, List<MenuItem> menuItems) {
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
            List<RouteRecord> children = buildRoute(item.getId(), menuItems);
            children.sort(Comparator.comparing(RouteRecord::getSort));
            routeRecord.setChildren(children);
            List<MenuName> menuNames = baseMapper.selectMenuName(item.getId());
            routeRecord.setI18ns(menuNames);
            routes.add(routeRecord);
        }
        routes.sort(Comparator.comparing(RouteRecord::getSort));
        return routes;
    }

}
