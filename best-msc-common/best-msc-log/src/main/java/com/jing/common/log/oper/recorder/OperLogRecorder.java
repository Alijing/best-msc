package com.jing.common.log.oper.recorder;

import com.jing.common.log.oper.model.OperLogRecord;

/**
 * 操作日志持久化接口
 */
public interface OperLogRecorder {

    /**
     * 保存操作日志
     *
     * @param record 日志记录
     */
    void record(OperLogRecord record);

}
