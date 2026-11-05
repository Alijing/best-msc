package com.jing.msc.cobweb.service.impl;

import com.alibaba.fastjson.util.ParameterizedTypeImpl;
import com.jing.common.core.base.R;
import com.jing.common.core.enums.ResultEnum;
import com.jing.common.core.exception.BizException;
import com.jing.common.core.util.SouthInterfaceUtils;
import com.jing.msc.cobweb.dto.crawl.*;
import com.jing.msc.cobweb.service.CrawlingService;
import com.jing.msc.cobweb.service.NovelService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author : jing
 * @projectName : magic
 * @packageName : com.jing.magic.service.impl
 * @date : 2021/11/12 10:19
 * @description :
 */
@Service("crawlingService")
public class CrawlingServiceImpl implements CrawlingService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${best_msc_collect.url:''}")
    private String bestMscCollectUrl;

    @Resource(name = "novelService")
    private NovelService novelService;

    @Override
    public AnalyzeResponse analyze(AnalyzeRequest request) {
        Assert.notNull(request, "请求参数不能为空");
        Assert.notNull(request.getUrl(), "URL不能为空");
        return sendHttpPost("analyze", AnalyzeResponse.class, request);
    }

    @Override
    public TaskCreatedResponse crawl(CrawlRequest request) {
        Assert.notNull(request, "请求参数不能为空");
        Assert.notNull(request.getUrl(), "URL不能为空");
        return sendHttpPost("crawl", TaskCreatedResponse.class, request);
    }

    @Override
    public ContentResponse content(ContentRequest request) {
        Assert.notNull(request, "请求参数不能为空");
        Assert.notNull(request.getUrl(), "URL不能为空");
        return sendHttpPost("content", ContentResponse.class, request);
    }

    @Override
    public ExtractResponse extract(ExtractRequest request) {
        Assert.notNull(request, "请求参数不能为空");
        Assert.notNull(request.getUrl(), "URL不能为空");
        return sendHttpPost("extract", ExtractResponse.class, request);
    }

    @Override
    public TaskCreatedResponse startCrawlTask(CrawlTaskRequest request) {
        Assert.notNull(request, "请求参数不能为空");
        Assert.notNull(request.getUrl(), "URL不能为空");
        return sendHttpPost("novel", TaskCreatedResponse.class, request);
    }

    @Override
    public TaskDeleted removeCrawlTask(String taskId) {
        Assert.hasText(taskId, "任务ID不能为空");
        TaskDeleted deleted = sendHttpDelete("/tasks/" + taskId, TaskDeleted.class);
        logger.info("Task deleted: {}", deleted);
        return deleted;
    }

    @Override
    public TaskStatusResponse taskStatus(String taskId) {
        Assert.hasText(taskId, "任务ID不能为空");
        return sendHttpGet("/tasks/" + taskId, TaskStatusResponse.class);
    }

    @Override
    public void taskChapters(String taskId, Integer type, Long targetId) {
        Assert.hasText(taskId, "任务ID不能为空");
        Assert.notNull(type, "类型不能为空");

        int offset = 0;
        int limit = 20;
        boolean withContent = true;
        List<ChapterItem> chapters = new ArrayList<>();
        while (true) {
            TaskChaptersResponse chaptersResp = sendHttpGet("/tasks/" + taskId + "/chapters?offset=" + offset +
                    "&limit=" + limit + "&with_content=" + withContent, TaskChaptersResponse.class);
            if (chaptersResp != null && chaptersResp.getChapters() != null) {
                chapters.addAll(chaptersResp.getChapters());
            }
            if (chaptersResp == null || chaptersResp.getChapters() == null || chaptersResp.getChapters().size() < limit) {
                break;
            }
            offset += limit;
        }

        if (CollectionUtils.isEmpty(chapters)) {
            return;
        }

        if (1 == type) {
            Assert.notNull(targetId, "目标ID不能为空");
            novelService.saveNovel(targetId, chapters);
        }

    }

    private <T> T sendHttpPost(String url, Type type, Object request) {
        ParameterizedType inner = new ParameterizedTypeImpl(new Type[]{type}, null, R.class);
        R<T> resp = SouthInterfaceUtils.sendHttpPostWithJson(bestMscCollectUrl + "/api/" + url,
                null, request, inner);
        return handleResponse(resp);
    }

    private <T> T sendHttpGet(String url, Type type) {
        ParameterizedType inner = new ParameterizedTypeImpl(new Type[]{type}, null, R.class);
        R<T> resp = SouthInterfaceUtils.sendHttpGet(bestMscCollectUrl + "/api/" + url,
                null, inner);
        return handleResponse(resp);
    }

    private <T> T sendHttpDelete(String url, Type type) {
        ParameterizedType inner = new ParameterizedTypeImpl(new Type[]{type}, null, R.class);
        R<T> resp = SouthInterfaceUtils.sendHttpDelete(bestMscCollectUrl + "/api/" + url, null, null, inner);
        return handleResponse(resp);
    }

    private <T> T handleResponse(R<T> resp) {
        logger.debug("analyze resp: {}", resp);

        if (!resp.isSuccess()) {
            logger.error("collect server error: {}", resp.getMsg());
            throw new BizException(ResultEnum.COLLECT_SERVER_ERROR);
        }

        if (Objects.isNull(resp.getData())) {
            logger.error("collect server return null data");
            throw new BizException(ResultEnum.DATA_NOT_EXIST);
        }
        return resp.getData();
    }

}
