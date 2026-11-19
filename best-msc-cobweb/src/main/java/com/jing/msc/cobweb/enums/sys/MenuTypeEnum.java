package com.jing.msc.cobweb.enums.sys;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects; // isDirectory / isMenu

/**
 * 菜单类型
 * <p>
 * 1 目录、2 菜单；3 按钮预留，本期不实现完整业务。
 *
 * @author jing
 */
@Getter
@AllArgsConstructor
public enum MenuTypeEnum {

    DIRECTORY(1, "目录"),
    MENU(2, "菜单"),
    /** 预留：按钮权限，本期不做完整业务 */
    BUTTON(3, "按钮");

    private final Integer value;
    private final String desc;

    public static MenuTypeEnum getByValue(Integer value) {
        if (value == null) {
            return null;
        }
        return switch (value) {
            case 1 -> DIRECTORY;
            case 2 -> MENU;
            case 3 -> BUTTON;
            default -> null;
        };
    }

    public static boolean isDirectory(Integer value) {
        return Objects.equals(DIRECTORY.value, value);
    }

    public static boolean isMenu(Integer value) {
        return Objects.equals(MENU.value, value);
    }
}
