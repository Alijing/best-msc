package com.jing.common.log.oper.event;

import com.jing.common.log.oper.model.OperLogRecord;
import org.springframework.context.ApplicationEvent;

/**
 * 操作日志事件
 */
public class OperLogEvent extends ApplicationEvent {

    private final OperLogRecord record;

    public OperLogEvent(Object source, OperLogRecord record) {
        super(source);
        this.record = record;
    }

    public OperLogRecord getRecord() {
        return record;
    }

}
