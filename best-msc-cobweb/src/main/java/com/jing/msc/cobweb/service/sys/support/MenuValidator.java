package com.jing.msc.cobweb.service.sys.support;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.jing.common.core.enums.ResultEnum;
import com.jing.common.core.exception.BizException;
import com.jing.msc.cobweb.entity.sys.Menu;
import com.jing.msc.cobweb.enums.sys.MenuTypeEnum;
import com.jing.msc.cobweb.enums.sys.Permission;
import com.jing.msc.cobweb.mapper.sys.MenuMapper;
import com.jing.msc.cobweb.vo.sys.MenuUpdate;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 菜单新增/编辑校验与字段规范化
 */
@Component
public class MenuValidator {

    private final MenuMapper menuMapper;

    public MenuValidator(MenuMapper menuMapper) {
        this.menuMapper = menuMapper;
    }

    public void validateMenu(MenuUpdate menu, boolean isUpdate) {
        if (menu == null) {
            throw new BizException(ResultEnum.PARAM_ERROR);
        }
        if (CollectionUtils.isEmpty(menu.getI18ns())) {
            throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "菜单名称不能为空");
        }
        if (StringUtils.isBlank(menu.getPath())) {
            throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "菜单路径不能为空");
        }
        menu.setPath(menu.getPath().trim());

        Integer type = menu.getType();
        if (type == null) {
            throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "菜单类型不能为空");
        }
        MenuTypeEnum typeEnum = MenuTypeEnum.getByValue(type);
        switch (typeEnum) {
            case null -> throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "菜单类型无效");
            case BUTTON -> throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "暂不支持按钮类型");
            case DIRECTORY, MENU -> {
                // ok
            }
        }

        Integer status = menu.getStatus();
        if (status != null && status != 0 && status != 1) {
            throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "菜单状态无效");
        }

        if (MenuTypeEnum.isMenu(type) && StringUtils.isBlank(menu.getPermKey())) {
            throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "菜单类型必须填写权限Key");
        }

        // 规范化并校验按钮权限；目录不允许配置
        menu.setPermission(normalizePermissionValues(menu.getPermission(), MenuTypeEnum.isDirectory(type)));

        if (pathExists(menu.getPath(), isUpdate ? menu.getId() : null)) {
            throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "路径已存在");
        }

        Long parentId = menu.getParentId() == null ? 0L : menu.getParentId();
        menu.setParentId(parentId);
        if (!Objects.equals(parentId, 0L)) {
            Menu parent = menuMapper.selectById(parentId);
            if (parent == null) {
                throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "上级菜单不存在");
            }
            Integer parentType = resolveType(parent);
            if (MenuTypeEnum.isMenu(parentType)) {
                throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "菜单节点下不能再挂下级");
            }
        }

        if (isUpdate) {
            Menu existing = menuMapper.selectById(menu.getId());
            if (existing == null) {
                throw new BizException(ResultEnum.DATA_NOT_EXIST);
            }
            Integer oldType = resolveType(existing);
            if (MenuTypeEnum.isDirectory(oldType) && MenuTypeEnum.isMenu(type) && hasChildren(menu.getId())) {
                throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "存在子节点，不能改为菜单类型");
            }
        }
    }

    public void normalizeMenuDefaults(Menu entity, MenuUpdate menu) {
        if (entity.getParentId() == null) {
            entity.setParentId(0L);
        }
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        if (entity.getType() == null) {
            entity.setType(MenuTypeEnum.MENU.getValue());
        }
        if (StringUtils.isBlank(menu.getPermKey())) {
            entity.setPermKey("");
        }
        // 与校验结果对齐，保证落库为合法数组
        entity.setPermission(menu.getPermission() == null ? new ArrayList<>() : menu.getPermission());
    }

    /**
     * 规范化菜单可配置按钮权限；非法值丢弃，目录强制为空
     */
    public List<String> normalizePermissionValues(List<String> raw, boolean directory) {
        if (directory || CollectionUtils.isEmpty(raw)) {
            return new ArrayList<>();
        }
        Set<String> values = new LinkedHashSet<>();
        for (String token : raw) {
            if (StringUtils.isBlank(token)) {
                continue;
            }
            Permission parsed = Permission.getByValue(token.trim());
            if (parsed != null) {
                values.add(parsed.getValue());
            }
        }
        return new ArrayList<>(values);
    }

    public boolean pathExists(String path, Long excludeId) {
        return menuMapper.selectCount(Wrappers.<Menu>lambdaQuery()
                .eq(Menu::getPath, path)
                .ne(Objects.nonNull(excludeId), Menu::getId, excludeId)) > 0;
    }

    public boolean hasChildren(Long menuId) {
        if (menuId == null) {
            return false;
        }
        return menuMapper.selectCount(Wrappers.<Menu>lambdaQuery().eq(Menu::getParentId, menuId)) > 0;
    }

    /**
     * 解析类型；旧数据无 type 时按是否有子节点兜底
     */
    public Integer resolveType(Menu menu) {
        if (menu == null) {
            return MenuTypeEnum.MENU.getValue();
        }
        if (menu.getType() != null) {
            return menu.getType();
        }
        return hasChildren(menu.getId())
                ? MenuTypeEnum.DIRECTORY.getValue()
                : MenuTypeEnum.MENU.getValue();
    }
}
