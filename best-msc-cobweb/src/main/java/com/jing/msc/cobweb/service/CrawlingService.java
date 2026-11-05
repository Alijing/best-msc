package com.jing.msc.cobweb.service;

import com.jing.msc.cobweb.dto.crawl.*;

/**
 * @author : jing
 * @projectName : magic
 * @packageName : com.jing.magic.service
 * @date : 2021/11/12 10:19
 * @description :
 */
public interface CrawlingService {
    /**
     * 章节内容分析
     *
     * @param request 请求参数
     * @return {@link AnalyzeResponse }
     */
    AnalyzeResponse analyze(AnalyzeRequest request);

    /**
     * 异步抓目录
     *
     * @param request 请求参数
     * @return {@link TaskCreatedResponse }
     */
    TaskCreatedResponse crawl(CrawlRequest request);

    /**
     * 同步抓一章正文
     *
     * @param request 请求参数
     * @return {@link ContentResponse }
     */
    ContentResponse content(ContentRequest request);
    /**
     * 同步抓一章正文
     *
     * @param request 请求参数
     * @return {@link ContentResponse }
     */
    ExtractResponse extract(ExtractRequest request);

    /**
     * 开始采集任务
     *
     * @param request 请求参数
     * @return {@link TaskCreatedResponse }
     */
    TaskCreatedResponse startCrawlTask(CrawlTaskRequest request);

    /**
     * 取消采集任务
     *
     * @param taskId 任务ID
     */
    TaskDeleted removeCrawlTask(String taskId);

    /**
     * 采集任务状态
     *
     * @param taskId 任务ID
     * @return {@link TaskStatusResponse }
     */
    TaskStatusResponse taskStatus(String taskId);

    /**
     * 获取章节列表
     *
     * @param taskId 任务ID
     * @param type 类型, 1:小说, 2:其他
     * @param targetId 目标ID
     */
    void taskChapters(String taskId, Integer type, Long targetId);

}
