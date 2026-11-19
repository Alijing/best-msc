package com.jing.common.core.serialize;

import java.lang.reflect.Type;
import java.util.Map;

/**
 * 对象属性类型映射（fastjson2 侧通过手动解析时参考；保留兼容入口）
 */
public class JsonObjectTypeProcessor {

    private final Map<String, Class<?>> classMapping;

    public JsonObjectTypeProcessor() {
        this(null);
    }

    public JsonObjectTypeProcessor(Map<String, Class<?>> classMapping) {
        this.classMapping = classMapping;
    }

    public Type resolve(String fieldName) {
        if (classMapping != null) {
            return classMapping.get(fieldName);
        }
        return null;
    }

    public Map<String, Class<?>> getClassMapping() {
        return classMapping;
    }
}
