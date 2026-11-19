package com.jing.msc.cobweb.service.sys.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.jing.common.core.enums.ResultEnum;
import com.jing.common.core.exception.BizException;
import com.jing.msc.cobweb.entity.sys.Menu;
import com.jing.msc.cobweb.entity.sys.MenuName;
import com.jing.msc.cobweb.enums.sys.I18nEnum;
import com.jing.msc.cobweb.mapper.sys.MenuMapper;
import com.jing.msc.cobweb.service.sys.MenuService;
import com.jing.msc.cobweb.service.sys.support.MenuTreeAssembler;
import com.jing.msc.cobweb.service.sys.support.MenuValidator;
import com.jing.msc.cobweb.util.UserUtil;
import com.jing.msc.cobweb.vo.sys.DictNode;
import com.jing.msc.cobweb.vo.sys.MenuNode;
import com.jing.msc.cobweb.vo.sys.MenuUpdate;
import com.jing.msc.cobweb.vo.sys.PathCheckResult;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 菜单管理实现
 */
@Service(value = "menuService")
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements MenuService {

    private final MenuTreeAssembler treeAssembler;
    private final MenuValidator menuValidator;

    public MenuServiceImpl(MenuTreeAssembler treeAssembler, MenuValidator menuValidator) {
        this.treeAssembler = treeAssembler;
        this.menuValidator = menuValidator;
    }

    @Override
    public List<MenuNode> menuTree() {
        List<MenuNode> menuNodes = baseMapper.selectAll(UserUtil.getI18n().getValue());
        return treeAssembler.buildMenuTree(menuNodes, 0L);
    }

    @Override
    public MenuUpdate detail(Long id) {
        if (Objects.isNull(id)) {
            throw new BizException(ResultEnum.PARAM_ERROR);
        }
        Menu menu = getById(id);
        if (Objects.isNull(menu)) {
            throw new BizException(ResultEnum.DATA_NOT_EXIST);
        }
        MenuUpdate menuUpdate = BeanUtil.copyProperties(menu, MenuUpdate.class);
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
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.NESTED)
    public boolean addMenu(MenuUpdate menu) {
        menuValidator.validateMenu(menu, false);
        Menu insert = BeanUtil.copyProperties(menu, Menu.class);
        menuValidator.normalizeMenuDefaults(insert, menu);
        String name = menu.getI18ns().stream()
                .filter(dictNode -> Objects.equals(UserUtil.getI18n().getValue(), dictNode.getId().intValue()))
                .findFirst()
                .map(DictNode::getName)
                .orElseThrow(() -> new BizException(ResultEnum.PARAM_ERROR.getCode(), "当前语言下的菜单名称不能为空"));
        insert.setName(name);
        boolean saved = save(insert);
        if (!saved) {
            throw new BizException(ResultEnum.SQL_EXCEPTION);
        }
        refreshMenuName(menu.getI18ns(), insert.getId());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.NESTED)
    public boolean editMenu(MenuUpdate menu) {
        if (Objects.isNull(menu.getId())) {
            throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "菜单Id不能为空");
        }
        menuValidator.validateMenu(menu, true);
        Menu update = BeanUtil.copyProperties(menu, Menu.class);
        menuValidator.normalizeMenuDefaults(update, menu);
        boolean updated = updateById(update);
        if (!updated) {
            throw new BizException(ResultEnum.SQL_EXCEPTION);
        }
        refreshMenuName(menu.getI18ns(), menu.getId());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.NESTED)
    public boolean deleteMenu(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            throw new BizException(ResultEnum.PARAM_ERROR);
        }
        long childCount = count(Wrappers.<Menu>lambdaQuery().in(Menu::getParentId, ids));
        if (childCount > 0) {
            throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "存在子节点，不能删除");
        }
        return removeByIds(ids);
    }

    @Override
    public PathCheckResult checkPathAvailable(String path, Long excludeId) {
        if (StringUtils.isBlank(path)) {
            return PathCheckResult.conflict("路径不能为空");
        }
        boolean exists = menuValidator.pathExists(path.trim(), excludeId);
        if (exists) {
            return PathCheckResult.conflict("路径已存在");
        }
        return PathCheckResult.ok();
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
}
