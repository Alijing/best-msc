package com.jing.common.log.oper.event;

import com.jing.common.log.oper.recorder.OperLogRecorder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;

/**
 * 操作日志异步监听器
 */
public class OperLogListener {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final ObjectProvider<OperLogRecorder> recorderProvider;

    public OperLogListener(ObjectProvider<OperLogRecorder> recorderProvider) {
        this.recorderProvider = recorderProvider;
    }

    /**
     * 异步落库
     */
    @Async("operLogExecutor")
    @EventListener
    public void onOperLog(OperLogEvent event) {
        OperLogRecorder recorder = recorderProvider.getIfAvailable();
        if (recorder == null) {
            logger.warn("未找到 OperLogRecorder 实现，操作日志未持久化: {}", event.getRecord().title());
            return;
        }
        try {
            recorder.record(event.getRecord());
        } catch (Exception ex) {
            logger.error("异步保存操作日志失败: {}", ex.getMessage(), ex);
        }
    }

}
