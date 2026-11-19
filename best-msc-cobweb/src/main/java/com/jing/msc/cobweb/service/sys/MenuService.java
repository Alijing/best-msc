package com.jing.msc.cobweb.service.sys;

import com.baomidou.mybatisplus.spring.service.IService;
import com.jing.msc.cobweb.entity.sys.Menu;
import com.jing.msc.cobweb.vo.sys.MenuNode;
import com.jing.msc.cobweb.vo.sys.MenuUpdate;
import com.jing.msc.cobweb.vo.sys.PathCheckResult;

import java.util.List;

/**
 * 菜单管理（CRUD）
 */
public interface MenuService extends IService<Menu> {

    /**
     * 获取菜单树列表（管理端）
     */
    List<MenuNode> menuTree();

    /**
     * 获取菜单详情
     */
    MenuUpdate detail(Long id);

    /**
     * 新增菜单
     */
    boolean addMenu(MenuUpdate route);

    /**
     * 编辑菜单
     */
    boolean editMenu(MenuUpdate route);

    /**
     * 删除菜单
     */
    boolean deleteMenu(List<Long> ids);

    /**
     * 校验菜单路径是否可用
     */
    PathCheckResult checkPathAvailable(String path, Long excludeId);
}
