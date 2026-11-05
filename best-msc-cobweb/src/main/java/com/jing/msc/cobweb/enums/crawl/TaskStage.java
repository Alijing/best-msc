package com.jing.msc.cobweb.enums.crawl;

import lombok.Getter;

/**
 * 任务阶段枚举
 *
 * @author : jing 
 * @since : 2026/10/22 14:08
 */
@Getter
public enum TaskStage {

    PENDING("pending", "已创建，尚未开始"),
    CATALOG("catalog", "正在抓目录"),
    CONTENT("content", "正在抓正文"),
    DONE("done", "结束");

    private final String stage;

    private final String description;

    TaskStage(String stage, String description) {
        this.stage = stage;
        this.description = description;
    }

}
