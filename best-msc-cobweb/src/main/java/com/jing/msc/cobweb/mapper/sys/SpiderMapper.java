package com.jing.msc.cobweb.mapper.sys;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jing.msc.cobweb.entity.sys.Role;
import com.jing.msc.cobweb.entity.sys.Spider;
import com.jing.msc.cobweb.entity.sys.SpiderDepartmentRef;
import com.jing.msc.cobweb.entity.sys.SpiderRoleRef;
import com.jing.msc.cobweb.vo.sys.DepartmentNode;
import com.jing.msc.cobweb.vo.sys.MenuNode;
import com.jing.msc.cobweb.vo.sys.SpiderInfo;
import com.jing.msc.cobweb.vo.sys.SpiderQueryParam;
import com.jing.msc.cobweb.vo.sys.UserPermRow;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author : jing
 * @projectName : best-msc
 * @packageName : com.jing.msc.cobweb.dao
 * @date : 2021/4/23 14:42
 * @description :
 */
public interface SpiderMapper extends BaseMapper<Spider> {


    /**
     * 通过用户Id查询权限行（菜单 permKey + 已授权按钮数组）
     *
     * @param spiderId 用户id
     * @return 权限行；多角色同一菜单可能多行，调用方去重展开
     */
    List<UserPermRow> selectPermRowsByUserId(@Param("spiderId") Long spiderId);

    /**
     * 查询全部启用菜单的权限配置（超管展开用）
     */
    List<UserPermRow> selectAllMenuPermRows();

    /**
     * 通过 用户Id 查询当前拥有的角色信息
     *
     * @param spiderId 用户id
     * @return {@link List}<{@link String}>
     */
    List<Role> selectRoleByUserId(@Param("spiderId") Long spiderId);

    /**
     * 通过 用户Id 查询当前拥有的角色信息
     *
     * @param spiderId 用户id
     * @param i18nId   i18nId
     * @return {@link List}<{@link String}>
     */
    List<MenuNode> selectMenuByUserId(@Param("spiderId") Long spiderId, @Param("i18nId") Integer i18nId);

    /**
     * 查询用户信息
     *
     * @param iPage 分页
     * @param query 查询条件
     * @return {@link List}<{@link DepartmentNode}>
     */
    List<SpiderInfo> selectByParams(IPage<SpiderInfo> iPage, @Param("query") SpiderQueryParam query);

    /**
     * 删除用户部门关联表数据
     *
     * @param spiderId 用户id
     * @return int 删除数量
     */
    int deleteSpiderDepartmentRef(@Param("spiderId") List<Long> spiderId);

    /**
     * 插入用户部门关联表数据
     *
     * @param ref 用户部门关联表数据
     * @return int
     */
    int insertSpiderDepartmentRef(@Param("ref") List<SpiderDepartmentRef> ref);

    /**
     * 删除用户角色关联表数据
     *
     * @param spiderId 用户id
     * @return int 删除数量
     */
    int deleteSpiderRoleRef(@Param("spiderId") List<Long> spiderId);

    /**
     * 插入用户角色关联表数据
     *
     * @param ref 用户角色关联表数据
     * @return int
     */
    int insertSpiderRoleRef(@Param("ref") List<SpiderRoleRef> ref);

}
