package com.jing.msc.cobweb.service.sys.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.jing.msc.cobweb.entity.sys.Menu;
import com.jing.msc.cobweb.entity.sys.Role;
import com.jing.msc.cobweb.entity.sys.RoleMenuPermission;
import com.jing.msc.cobweb.enums.sys.MenuTypeEnum;
import com.jing.msc.cobweb.enums.sys.Permission;
import com.jing.msc.cobweb.enums.sys.RoleStatusEnum;
import com.jing.msc.cobweb.mapper.sys.MenuMapper;
import com.jing.msc.cobweb.mapper.sys.RoleMapper;
import com.jing.msc.cobweb.service.sys.MenuQueryService;
import com.jing.msc.cobweb.service.sys.RoleService;
import com.jing.msc.cobweb.vo.sys.*;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import jakarta.annotation.Resource;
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
 * @since : 2023-07-21 17:27:54
 */
@Service(value = "roleService")
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource(name = "menuQueryService")
    private MenuQueryService menuQueryService;

    @Resource
    private MenuMapper menuMapper;

    @Override
    public IPage<Role> roleList(Role role, Long current, Long size) {
        IPage<Role> page = new Page<>(current, size);
        QueryWrapper<Role> wrapper = new QueryWrapper<>();
        if (!Objects.isNull(role) && StringUtils.isNotBlank(role.getName())) {
            wrapper.like("name", role.getName());
        }
        return page(page, wrapper);
    }

    @Override
    public List<Role> simpleList() {
        QueryWrapper<Role> query = new QueryWrapper<>();
        query.select("id", "name");
        query.eq("status", 0);
        query.orderByDesc("create_time");
        List<Role> list = list(query);
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.NESTED)
    public Long saveOrUpdate(RoleInfo target) {
        Role role = new Role();
        if (Objects.nonNull(target.getId())) {
            role.setId(target.getId());
        }
        role.setName(target.getName());
        role.setCode(target.getCode());
        role.setStatus(RoleStatusEnum.getByValue(target.getStatus()));
        role.setRemark(target.getRemark());
        boolean update = saveOrUpdate(role);
        if (!update) {
            throw new RuntimeException("保存角色信息失败");
        }

        // permission != null 才覆盖；未传则不改菜单权限
        if (Objects.nonNull(target.getPermission())) {
            refreshRoleMenuPermission(role.getId(), target.getPermission());
        }
        return role.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.NESTED)
    public boolean assignMenuPermission(long roleId, List<RoleMenuPerm> roleMenuPerms) {
        Role role = getById(roleId);
        Assert.notNull(role, "角色不存在");
        refreshRoleMenuPermission(roleId, roleMenuPerms);
        return true;
    }

    private void refreshRoleMenuPermission(Long id, List<RoleMenuPerm> permission) {
        if (Objects.isNull(id)) {
            return;
        }
        baseMapper.deleteRoleMenuPermissionRef(id);
        if (CollectionUtils.isEmpty(permission)) {
            return;
        }

        // 加载菜单可配置权限，角色授权只能是其子集
        Map<Long, List<String>> availableByMenu = loadAvailablePermissions(
                permission.stream()
                        .filter(Objects::nonNull)
                        .map(RoleMenuPerm::getMenuId)
                        .filter(Objects::nonNull)
                        .distinct()
                        .collect(Collectors.toList()));

        List<RoleMenuPermission> rmps = new ArrayList<>();
        for (RoleMenuPerm perm : permission) {
            if (Objects.isNull(perm) || Objects.isNull(perm.getMenuId())) {
                continue;
            }
            RoleMenuPermission rmp = new RoleMenuPermission();
            rmp.setId(IdWorker.getId());
            rmp.setRoleId(id);
            rmp.setMenuId(perm.getMenuId());
            rmp.setPermission(normalizePermissionValues(
                    perm.getPermission(), availableByMenu.get(perm.getMenuId())));
            rmps.add(rmp);
        }

        if (CollectionUtils.isNotEmpty(rmps)) {
            baseMapper.insertRoleMenuPermissionRef(rmps);
        }
    }

    /**
     * 批量读取菜单可配置按钮权限
     */
    private Map<Long, List<String>> loadAvailablePermissions(List<Long> menuIds) {
        if (CollectionUtils.isEmpty(menuIds)) {
            return Collections.emptyMap();
        }
        List<Menu> menus = menuMapper.selectList(Wrappers.<Menu>lambdaQuery()
                .select(Menu::getId, Menu::getPermission)
                .in(Menu::getId, menuIds));
        if (CollectionUtils.isEmpty(menus)) {
            return Collections.emptyMap();
        }
        Map<Long, List<String>> map = new HashMap<>();
        for (Menu menu : menus) {
            map.put(menu.getId(),
                    CollectionUtils.isEmpty(menu.getPermission())
                            ? Collections.emptyList()
                            : menu.getPermission());
        }
        return map;
    }

    /**
     * 校验并规范化权限值：合法枚举 ∩ 菜单可配置清单；空则仅菜单可见
     */
    private List<String> normalizePermissionValues(List<String> raw, List<String> available) {
        if (CollectionUtils.isEmpty(raw)) {
            return null;
        }
        Set<String> allow = available == null ? Collections.emptySet() : new HashSet<>(available);
        List<String> values = new ArrayList<>();
        for (String token : raw) {
            if (StringUtils.isBlank(token)) {
                continue;
            }
            Permission parsed = Permission.getByValue(token.trim());
            if (Objects.isNull(parsed)) {
                continue;
            }
            // 菜单未声明可用操作时，不授予任何按钮权限
            if (!allow.contains(parsed.getValue())) {
                continue;
            }
            values.add(parsed.getValue());
        }
        return values.isEmpty() ? null : values;
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.NESTED)
    public boolean delete(List<Long> ids) {
        boolean removed = removeByIds(ids);
        if (!removed) {
            throw new RuntimeException("删除角色失败");
        }
        ids.forEach(id -> refreshRoleMenuPermission(id, null));
        return true;
    }

    @Override
    public boolean codeValid(Long id, String code) {
        QueryWrapper<Role> query = new QueryWrapper<>();
        if (Objects.nonNull(id)) {
            Role byId = getById(id);
            if (Objects.nonNull(byId) && Objects.equals(byId.getCode(), code)) {
                return true;
            } else {
                query.eq("code", code);
                return count(query) == 0;
            }
        }
        query.eq("code", code);
        return count(query) == 0;
    }

    @Override
    public RoleInfo roleInfo(long id) {
        Role role = getById(id);
        Assert.notNull(role, "角色不存在");

        RoleInfo ret = new RoleInfo();
        ret.setId(role.getId());
        ret.setName(role.getName());
        ret.setCode(role.getCode());
        ret.setStatus(role.getStatus().getValue());
        ret.setRemark(role.getRemark());

        List<RoleMenuPerm> roleMenuPerms = menuQueryService.menuPermsByRole(Collections.singletonList(id), null);
        ret.setPermission(roleMenuPerms);
        return ret;
    }

    @Override
    public List<RoleMenuTreeNode> roleMenuPermission(long roleId) {
        Role role = getById(roleId);
        Assert.notNull(role, "角色不存在");

        Map<Long, List<String>> assigned = new HashMap<>();
        List<RoleMenuPerm> roleMenuPerms = menuQueryService.menuPermsByRole(Collections.singletonList(roleId), null);
        if (CollectionUtils.isNotEmpty(roleMenuPerms)) {
            for (RoleMenuPerm perm : roleMenuPerms) {
                if (Objects.isNull(perm) || Objects.isNull(perm.getMenuId())) {
                    continue;
                }
                assigned.put(perm.getMenuId(),
                        CollectionUtils.isEmpty(perm.getPermission())
                                ? Collections.emptyList()
                                : perm.getPermission());
            }
        }

        return toRoleMenuTree(menuQueryService.allSimpleMenuTree(), assigned);
    }

    private List<RoleMenuTreeNode> toRoleMenuTree(List<MenuSimpleInfo> menus, Map<Long, List<String>> assigned) {
        if (CollectionUtils.isEmpty(menus)) {
            return Collections.emptyList();
        }
        List<RoleMenuTreeNode> nodes = new ArrayList<>();
        for (MenuSimpleInfo menu : menus) {
            RoleMenuTreeNode node = new RoleMenuTreeNode();
            node.setId(menu.getId());
            node.setParentId(menu.getParentId());
            node.setName(menu.getName());
            node.setType(menu.getType());
            boolean checked = assigned.containsKey(menu.getId());
            node.setChecked(checked);
            // 目录仅菜单可见，操作权限落在叶子菜单上
            boolean directory = MenuTypeEnum.isDirectory(menu.getType());
            List<String> available = directory || CollectionUtils.isEmpty(menu.getPermission())
                    ? new ArrayList<>()
                    : new ArrayList<>(menu.getPermission());
            node.setAvailablePermissions(available);
            node.setPermissions(
                    checked && !directory
                            ? new ArrayList<>(assigned.get(menu.getId()))
                            : new ArrayList<>());
            node.setChildren(toRoleMenuTree(menu.getChildren(), assigned));
            nodes.add(node);
        }
        return nodes;
    }

    @Override
    public List<DictNode> dicts(String name) {
        QueryWrapper<Role> query = new QueryWrapper<>();
        if (StringUtils.isNotBlank(name)) {
            query.like("name", name);
        }
        List<Role> list = list(query);
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        return list.stream().map(role -> {
            DictNode dictNode = new DictNode();
            dictNode.setId(role.getId());
            dictNode.setName(role.getName());
            return dictNode;
        }).collect(Collectors.toList());
    }

}
