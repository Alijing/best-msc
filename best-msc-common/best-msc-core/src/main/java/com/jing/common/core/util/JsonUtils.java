package com.jing.common.core.util;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.alibaba.fastjson2.util.ParameterizedTypeImpl;
import com.alibaba.fastjson2.filter.Filter;
import com.jing.common.core.serialize.JsonDateSerializer;
import com.jing.common.core.serialize.JsonLongArrayFilter;
import com.jing.common.core.serialize.JsonLongSerializer;
import com.jing.common.core.serialize.JsonPropertyFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : jing
 * @since : 2024/7/3 11:44
 */
public class JsonUtils {

    private static final Logger logger = LoggerFactory.getLogger(JsonUtils.class);

    static {
        JSON.register(Date.class, new JsonDateSerializer());
        JSON.register(java.sql.Date.class, new JsonDateSerializer());
        JSON.register(java.sql.Timestamp.class, new JsonDateSerializer());
        JSON.register(LocalDateTime.class, new JsonDateSerializer());
        JSON.register(Long.class, JsonLongSerializer.instance);
        JSON.register(Long.TYPE, JsonLongSerializer.instance);
        JSON.register(BigDecimal.class, (out, obj, fieldName, fieldType, features) -> {
            if (obj == null) {
                out.writeNull();
            } else {
                out.writeString(obj.toString());
            }
        });
        JSON.register(BigInteger.class, (out, obj, fieldName, fieldType, features) -> {
            if (obj == null) {
                out.writeNull();
            } else {
                out.writeString(obj.toString());
            }
        });
    }

    public static String mongo4listToNumberLongJson(List<Long> list) {
        StringBuilder json = new StringBuilder("[");
        if (list != null && !list.isEmpty()) {
            for (int i = 0; i < list.size(); i++) {
                Long one = list.get(i);
                if (i == 0) {
                    json.append("NumberLong('").append(one).append("')");
                } else {
                    json.append(",NumberLong('").append(one).append("')");
                }
            }
        }
        json.append("]");
        return json.toString();
    }

    public static <T> T toBean(String json, Type clazz) {
        return toBean(json, clazz, null);
    }

    public static <T> T toBean(String json, Class<T> clazz) {
        return toBean(json, clazz, null);
    }

    @SuppressWarnings("unchecked")
    public static <T> T toBean(String json, Class<T> clazz, final Map<String, Class<?>> classMapping) {
        if (json == null || clazz == null) {
            return null;
        }
        if (clazz == String.class) {
            return (T) json;
        }
        try {
            // 明确类型解析，不开启 SupportAutoType（避免反序列化风险）
            return JSON.parseObject(json, clazz);
        } catch (Exception e) {
            logger.error("", e);
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T toBean(String json, Type clazz, final Map<String, Class<?>> classMapping) {
        if (json == null || clazz == null) {
            return null;
        }
        if (clazz == String.class) {
            return (T) json;
        }
        try {
            return JSON.parseObject(json, clazz);
        } catch (Exception e) {
            logger.error("", e);
            return null;
        }
    }

    public static String toJson(Object source) {
        if (source == null) {
            return null;
        }
        return JSON.toJSONString(source, new Filter[]{new JsonLongArrayFilter()}, JSONWriter.Feature.WriteMapNullValue);
    }

    public static String toJson(Object source, String... filterProperties) {
        if (source == null) {
            return null;
        }
        Filter[] filters = {new JsonPropertyFilter(filterProperties), new JsonLongArrayFilter()};
        return JSON.toJSONString(source, filters, JSONWriter.Feature.WriteMapNullValue);
    }

    public static String toJson(Object source, JSONWriter.Feature... features) {
        if (source == null) {
            return null;
        }
        if (features == null || features.length == 0) {
            return JSON.toJSONString(source, new Filter[]{new JsonLongArrayFilter()});
        }
        return JSON.toJSONString(source, new Filter[]{new JsonLongArrayFilter()}, features);
    }

    public static Map<String, Object> toMap(String jsonStr) {
        return toBean(jsonStr, Map.class);
    }

    public static List<Object> toList(String jsonStr) {
        return toList(jsonStr, null);
    }

    public static <T> List<T> toList(String jsonStr, Class<T> elementClass) {
        return toList(jsonStr, (Type) elementClass);
    }

    public static <T> List<T> toList(String jsonStr, Type elementClass) {
        if (jsonStr == null) {
            return null;
        }
        Type listType = new ParameterizedTypeImpl(new Type[]{elementClass}, null, List.class);
        return JsonUtils.toBean(jsonStr, listType);
    }

    public static String formatJson(String jsonStr) {
        if (null == jsonStr || jsonStr.isEmpty()) {
            return "";
        }
        jsonStr = jsonStr.replace(" ", "");
        StringBuilder sb = new StringBuilder();
        char last = '\0';
        char current = '\0';
        int indent = 0;
        boolean isInQuotationMarks = false;
        for (int i = 0; i < jsonStr.length(); i++) {
            last = current;
            current = jsonStr.charAt(i);
            switch (current) {
                case '"':
                    if (last != '\\') {
                        isInQuotationMarks = !isInQuotationMarks;
                    }
                    sb.append(current);
                    break;
                case '{':
                case '[':
                    sb.append(current);
                    if (!isInQuotationMarks) {
                        sb.append('\n');
                        indent++;
                        addIndentBlank(sb, indent);
                    }
                    break;
                case '}':
                case ']':
                    if (!isInQuotationMarks) {
                        sb.append('\n');
                        indent--;
                        addIndentBlank(sb, indent);
                    }
                    sb.append(current);
                    break;
                case ',':
                    sb.append(current);
                    if (last != '\\' && !isInQuotationMarks) {
                        sb.append('\n');
                        addIndentBlank(sb, indent);
                    }
                    break;
                default:
                    sb.append(current);
            }
        }
        return sb.toString();
    }

    private static void addIndentBlank(StringBuilder sb, int indent) {
        for (int i = 0; i < indent; i++) {
            sb.append("  ");
        }
    }
}
