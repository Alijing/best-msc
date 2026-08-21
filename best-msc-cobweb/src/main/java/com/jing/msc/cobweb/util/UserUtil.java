package com.jing.msc.cobweb.util;

import com.jing.common.core.enums.ResultEnum;
import com.jing.common.core.exception.CustomException;
import com.jing.msc.cobweb.common.UserContext;
import com.jing.msc.cobweb.entity.vo.LoginUser;
import com.jing.msc.cobweb.enums.sys.I18nEnum;

import java.util.ArrayList;
import java.util.List;

/**
 * 当前登录用户信息工具类
 * <p>
 * 已迁移至新的 {@link UserContext}。
 *
 * @author jing
 * @since 2024/11/20
 */
public class UserUtil {

    /**
     * 获取当前登录用户信息
     *
     * @return {@link LoginUser}
     */
    public static LoginUser getUserInfo() {
        LoginUser user = UserContext.get();
        if (user == null) {
            throw new CustomException(ResultEnum.UN_Login);
        }
        return user;
    }

    /**
     * 获取当前登录用户ID
     *
     * @return {@link Long}
     */
    public static Long getUserId() {
        return UserContext.getUserId();
    }

    /**
     * 获取当前登录用户姓名
     *
     * @return {@link String}
     */
    public static String getUserName() {
        LoginUser user = getUserInfo();
        return user.getNickname();
    }

    /**
     * 获取当前登录用户账号
     *
     * @return {@link String}
     */
    public static String getUserAccount() {
        LoginUser user = getUserInfo();
        return user.getUsername();
    }

    /**
     * 获取当前登录用户角色编码列表
     *
     * @return {@link List<String>}
     */
    public static List<String> getRole() {
        LoginUser user = getUserInfo();
        List<String> roles = user.getRoles();
        if (roles == null) {
            return new ArrayList<>();
        }
        return roles;
    }

    /**
     * 判断当前登录用户是否拥有指定角色
     *
     * @param roleCode 角色编码
     * @return boolean
     */
    public static boolean hasRole(String roleCode) {
        List<String> roles = getRole();
        return roles.contains(roleCode);
    }

    /**
     * 获取当前登录用户语言
     *
     * @return {@link I18nEnum}
     */
    public static I18nEnum getI18n() {
        // 新的 LoginUser 中不包含 i18n，暂时返回默认值
        return I18nEnum.zh_CN;
    }
}
