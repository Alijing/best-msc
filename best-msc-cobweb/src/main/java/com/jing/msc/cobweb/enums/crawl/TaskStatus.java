package com.jing.msc.cobweb.enums.crawl;

import lombok.Getter;

/**
 * 任务状态枚举
 *
 * @author : jing 
 * @since : 2026/10/22 11:46
 */
@Getter
public enum TaskStatus {

    PENDING("pending", "已创建，尚未开始"),
    RUNNING("running", "正在运行"),
    COMPLETED("completed", "已完成"),
    FAILED("failed", "失败");

    private final String status;

    private final String description;

    TaskStatus(String status, String description) {
        this.status = status;
        this.description = description;
    }

}
