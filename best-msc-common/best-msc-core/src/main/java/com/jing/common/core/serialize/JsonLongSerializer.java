package com.jing.common.core.serialize;

import com.alibaba.fastjson2.JSONWriter;
import com.alibaba.fastjson2.writer.ObjectWriter;

import java.lang.reflect.Type;

/**
 * Long 超过 15 位时序列化为字符串，避免前端精度丢失。
 */
public class JsonLongSerializer implements ObjectWriter<Object> {

    public static final JsonLongSerializer instance = new JsonLongSerializer();

    @Override
    public void write(JSONWriter jsonWriter, Object object, Object fieldName, Type fieldType, long features) {
        if (object == null) {
            jsonWriter.writeNumberNull();
            return;
        }
        if (object instanceof Long) {
            long value = (Long) object;
            String strVal = Long.toString(value);
            if (strVal.length() >= 16) {
                jsonWriter.writeString(strVal);
            } else {
                jsonWriter.writeInt64(value);
            }
            return;
        }
        jsonWriter.writeString(object.toString());
    }
}
