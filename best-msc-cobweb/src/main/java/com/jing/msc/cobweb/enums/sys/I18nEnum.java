package com.jing.msc.cobweb.enums.sys;

import com.baomidou.mybatisplus.annotation.IEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author : jing 
 * @since : 2026/4/24 14:36
 */
@Getter
@AllArgsConstructor
public enum I18nEnum implements IEnum<Integer> {

    zh_CN(0, "中文", "zh_CN"),
    en_US(1, "English", "en_US");


    private final Integer value;

    private final String name;

    private final String code;

    @Override
    public String toString() {
        return this.getName();
    }

    public static I18nEnum getByCode(String code) {
        for (I18nEnum item : I18nEnum.values()) {
            if (item.getCode().equals(code)) {
                return item;
            }
        }
        return null;
    }

    public static I18nEnum getByValue(Integer value) {
        for (I18nEnum item : I18nEnum.values()) {
            if (item.getValue().equals(value)) {
                return item;
            }
        }
        return null;
    }

}
