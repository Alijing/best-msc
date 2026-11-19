package com.jing.msc.cobweb.service.impl;

import com.alibaba.fastjson2.util.ParameterizedTypeImpl;
import com.jing.common.core.base.R;
import com.jing.common.core.enums.ResultEnum;
import com.jing.common.core.exception.BizException;
import com.jing.common.core.util.JsonUtils;
import com.jing.msc.cobweb.dto.crawl.*;
import com.jing.msc.cobweb.service.CrawlingService;
import com.jing.msc.cobweb.service.book.NovelService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestClient;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;

/**
 * 采集服务：RestClient 调下游 + 虚拟线程并行补正文
 */
@Service("crawlingService")
public class CrawlingServiceImpl implements CrawlingService {

    private static final int CONTENT_PARALLELISM = 8;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final RestClient collectRestClient;
    private final NovelService novelService;

    public CrawlingServiceImpl(@Qualifier("collectRestClient") RestClient collectRestClient,
                               @Lazy NovelService novelService) {
        this.collectRestClient = collectRestClient;
        this.novelService = novelService;
    }

    @Override
    public AnalyzeResponse analyze(AnalyzeRequest request) {
        Assert.notNull(request, "请求参数不能为空");
        Assert.hasText(request.url(), "URL不能为空");
        return sendHttpPost("analyze", AnalyzeResponse.class, request);
    }

    @Override
    public TaskCreatedResponse crawl(CrawlRequest request) {
        Assert.notNull(request, "请求参数不能为空");
        Assert.hasText(request.url(), "URL不能为空");
        return sendHttpPost("crawl", TaskCreatedResponse.class, request);
    }

    @Override
    public ContentResponse content(ContentRequest request) {
        Assert.notNull(request, "请求参数不能为空");
        Assert.hasText(request.url(), "URL不能为空");
        return sendHttpPost("content", ContentResponse.class, request);
    }

    @Override
    public ExtractResponse extract(ExtractRequest request) {
        Assert.notNull(request, "请求参数不能为空");
        Assert.hasText(request.url(), "URL不能为空");
        return sendHttpPost("extract", ExtractResponse.class, request);
    }

    @Override
    public TaskCreatedResponse startCrawlTask(CrawlTaskRequest request) {
        Assert.notNull(request, "请求参数不能为空");
        Assert.hasText(request.url(), "URL不能为空");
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
        // 先拉目录，正文用虚拟线程并行补齐
        boolean withContent = false;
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

        fillChapterContentsParallel(chapters);

        if (1 == type) {
            Assert.notNull(targetId, "目标ID不能为空");
            novelService.saveNovel(targetId, chapters);
        }
    }

    /**
     * 虚拟线程并行抓取缺失正文，信号量限制并发，避免打爆下游与本地连接池
     */
    private void fillChapterContentsParallel(List<ChapterItem> chapters) {
        List<ChapterItem> needFill = chapters.stream()
                .filter(ch -> ch != null && StringUtils.isNotBlank(ch.getUrl()) && StringUtils.isBlank(ch.getContent()))
                .toList();
        if (needFill.isEmpty()) {
            return;
        }
        Semaphore limiter = new Semaphore(CONTENT_PARALLELISM);
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<?>> futures = new ArrayList<>(needFill.size());
            for (ChapterItem chapter : needFill) {
                futures.add(executor.submit(() -> {
                    limiter.acquireUninterruptibly();
                    try {
                        ContentRequest request = new ContentRequest(
                                chapter.getUrl(), null, true, 20, false, true);
                        ContentResponse resp = content(request);
                        if (resp == null) {
                            chapter.setContentError("采集返回空");
                            return;
                        }
                        chapter.setContent(resp.content());
                        chapter.setContentPages(resp.pagesCrawled());
                        chapter.setContentError(resp.error());
                    } catch (Exception e) {
                        logger.error("并行抓取章节正文失败 url={}", chapter.getUrl(), e);
                        chapter.setContentError(e.getMessage());
                    } finally {
                        limiter.release();
                    }
                }));
            }
            for (Future<?> future : futures) {
                try {
                    future.get();
                } catch (Exception e) {
                    logger.error("等待章节正文任务失败", e);
                }
            }
        }
    }

    private <T> T sendHttpPost(String path, Type type, Object request) {
        String body = collectRestClient.post()
                .uri("/api/{path}", path)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(String.class);
        return handleResponse(parseR(body, type));
    }

    private <T> T sendHttpGet(String path, Type type) {
        String body = collectRestClient.get()
                .uri("/api{path}", path.startsWith("/") ? path : "/" + path)
                .retrieve()
                .body(String.class);
        return handleResponse(parseR(body, type));
    }

    private <T> T sendHttpDelete(String path, Type type) {
        String body = collectRestClient.delete()
                .uri("/api{path}", path.startsWith("/") ? path : "/" + path)
                .retrieve()
                .body(String.class);
        return handleResponse(parseR(body, type));
    }

    @SuppressWarnings("unchecked")
    private <T> R<T> parseR(String body, Type dataType) {
        if (body == null || body.isBlank()) {
            return null;
        }
        ParameterizedType inner = new ParameterizedTypeImpl(new Type[]{dataType}, null, R.class);
        return (R<T>) JsonUtils.toBean(body, inner, null);
    }

    private <T> T handleResponse(R<T> resp) {
        logger.debug("collect resp: {}", resp);

        if (resp == null) {
            throw new BizException(ResultEnum.COLLECT_SERVER_ERROR);
        }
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
