package com.jing.common.core.serialize;

import com.alibaba.fastjson2.filter.PropertyFilter;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Set;

/**
 * 对象转换 json 属性过滤器
 */
public class JsonPropertyFilter implements PropertyFilter {

    private String[] fields;
    private boolean ignoreColl = false;

    public JsonPropertyFilter() {
    }

    public JsonPropertyFilter(String... fields) {
        this.fields = fields;
    }

    public JsonPropertyFilter(boolean ignoreColl, String... fields) {
        this.fields = fields;
        this.ignoreColl = ignoreColl;
    }

    public JsonPropertyFilter(boolean ignoreColl) {
        this.ignoreColl = ignoreColl;
    }

    @Override
    public boolean apply(Object source, String name, Object value) {
        if (value == null) {
            return false;
        }

        Field declaredField = null;
        try {
            declaredField = source.getClass().getDeclaredField(name);
        } catch (NoSuchFieldException ignored) {
        }

        if (declaredField != null && ignoreColl) {
            if (declaredField.getType() == Collection.class || declaredField.getType() == Set.class) {
                return false;
            }
        }

        if (fields != null && fields.length > 0) {
            return !contains(fields, name);
        }
        return true;
    }

    private boolean contains(String[] arr, String name) {
        for (String item : arr) {
            if (name.equals(item)) {
                return true;
            }
        }
        return false;
    }

    public String[] getFields() {
        return fields;
    }

    public void setFields(String... fields) {
        this.fields = fields;
    }

    public boolean isIgnoreColl() {
        return ignoreColl;
    }

    public void setIgnoreColl(boolean ignoreColl) {
        this.ignoreColl = ignoreColl;
    }
}
