package com.jing.common.core.config;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.alibaba.fastjson2.support.config.FastJsonConfig;
import com.alibaba.fastjson2.support.spring6.http.converter.FastJsonHttpMessageConverter;
import com.jing.common.core.serialize.JsonDateSerializer;
import com.jing.common.core.serialize.JsonLongSerializer;
import com.jing.common.core.serialize.LocalDateTimeDeserializer;
import org.springframework.boot.http.converter.autoconfigure.ServerHttpMessageConvertersCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Fastjson2 全局序列化与 HTTP 消息转换配置（Boot 4 ServerHttpMessageConvertersCustomizer）
 *
 * @author : jing
 * @projectName : best-msc
 * @packageName : com.jing.msc.config
 * @date : 2021/4/20 20:35
 * @description :
 */
@Configuration
public class JsonConfig {

    static {
        JSON.register(LocalDateTime.class, new LocalDateTimeDeserializer());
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

    @Bean
    public ServerHttpMessageConvertersCustomizer fastJsonServerCustomizer(Environment environment) {
        FastJsonHttpMessageConverter converter = new FastJsonHttpMessageConverter();
        FastJsonConfig config = new FastJsonConfig();
        // 生产关闭 PrettyFormat，减小响应体积；本地/开发可保留
        boolean pretty = environment.matchesProfiles("local", "dev", "default");
        if (pretty) {
            config.setWriterFeatures(JSONWriter.Feature.PrettyFormat, JSONWriter.Feature.WriteEnumUsingToString);
        } else {
            config.setWriterFeatures(JSONWriter.Feature.WriteEnumUsingToString);
        }
        List<MediaType> mediaTypes = new ArrayList<>();
        mediaTypes.add(MediaType.APPLICATION_JSON);
        converter.setSupportedMediaTypes(mediaTypes);
        converter.setFastJsonConfig(config);
        return builder -> builder.withJsonConverter(converter);
    }
}
