package com.jing.common.core.serialize;

import com.alibaba.fastjson2.filter.ValueFilter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 处理值大于 15 位的长整形数组（或 List），转换为字符串数组
 */
public class JsonLongArrayFilter implements ValueFilter {

    @Override
    public Object apply(Object object, String name, Object value) {
        if (value == null) {
            return null;
        }
        Class<?> aClass = value.getClass();
        if (!(value instanceof List) && !aClass.isArray()) {
            return value;
        }
        return convertLong(value);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private Object convertLong(Object value) {
        Class<?> aClass = value.getClass();
        List valueList;
        if (value instanceof List) {
            valueList = (List) value;
        } else if (aClass.isArray()) {
            if (Long.class.isAssignableFrom(aClass.getComponentType())) {
                valueList = Arrays.stream((Long[]) value).collect(Collectors.toList());
            } else if (Long.TYPE.isAssignableFrom(aClass.getComponentType())) {
                valueList = Arrays.stream((long[]) value).boxed().collect(Collectors.toList());
            } else {
                return value;
            }
        } else {
            return value;
        }

        List result = new ArrayList();
        for (Object item : valueList) {
            Object temp = null;
            if (item == null) {
                result.add(null);
                continue;
            }
            if (Long.class.isAssignableFrom(item.getClass()) || Long.TYPE.isAssignableFrom(item.getClass())) {
                Long aLong = (Long) item;
                if (aLong > 999999999999999L) {
                    temp = item.toString();
                }
            } else if (item instanceof List) {
                temp = convertLong(item);
            } else if (item.getClass().isArray()) {
                temp = convertLong(item);
            }
            result.add(temp != null ? temp : item);
        }
        return result;
    }
}
