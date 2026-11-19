package com.jing.common.core.serialize;

import com.alibaba.fastjson2.JSONWriter;
import com.alibaba.fastjson2.writer.ObjectWriter;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;

/**
 * 日期序列化处理类
 */
public class JsonDateSerializer implements ObjectWriter<Object> {

    private final String dateFormat = "yyyy-MM-dd";
    private final String datetimeFormat = "yyyy-MM-dd HH:mm:ss";
    private final SimpleDateFormat simpleDateTimeFormatter = new SimpleDateFormat(datetimeFormat, Locale.CHINA);
    private final SimpleDateFormat simpleDateFormat = new SimpleDateFormat(dateFormat, Locale.CHINA);
    private final DateTimeFormatter localDateTimeformatter = DateTimeFormatter.ofPattern(datetimeFormat, Locale.CHINA);

    @Override
    public void write(JSONWriter jsonWriter, Object object, Object fieldName, Type fieldType, long features) {
        if (object == null) {
            jsonWriter.writeNull();
            return;
        }
        if (object instanceof LocalDateTime) {
            jsonWriter.writeString(localDateTimeformatter.format((LocalDateTime) object));
            return;
        }
        if (object instanceof java.sql.Timestamp) {
            jsonWriter.writeString(simpleDateTimeFormatter.format(new Date(((java.sql.Timestamp) object).getTime())));
            return;
        }
        if (object instanceof java.sql.Date) {
            jsonWriter.writeString(simpleDateFormat.format(new Date(((java.sql.Date) object).getTime())));
            return;
        }
        if (object instanceof Date) {
            jsonWriter.writeString(simpleDateFormat.format((Date) object));
            return;
        }
        jsonWriter.writeString(object.toString());
    }
}
