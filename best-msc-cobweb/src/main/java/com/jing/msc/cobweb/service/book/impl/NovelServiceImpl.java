package com.jing.msc.cobweb.service.book.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Assert;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.jing.common.core.base.R;
import com.jing.common.core.enums.ResultEnum;
import com.jing.common.core.exception.BizException;
import com.jing.msc.cobweb.common.PageResult;
import com.jing.msc.cobweb.dto.crawl.ChapterItem;
import com.jing.msc.cobweb.dto.crawl.ContentRequest;
import com.jing.msc.cobweb.dto.crawl.ContentResponse;
import com.jing.msc.cobweb.entity.book.NovelChapter;
import com.jing.msc.cobweb.entity.book.NovelContent;
import com.jing.msc.cobweb.entity.book.Novel;
import com.jing.msc.cobweb.mapper.book.NovelMapper;
import com.jing.msc.cobweb.service.CrawlingService;
import com.jing.msc.cobweb.service.book.NovelChapterService;
import com.jing.msc.cobweb.service.book.NovelContentService;
import com.jing.msc.cobweb.service.book.NovelService;
import com.jing.msc.cobweb.vo.NovelVo;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author : jing
 * @projectName : magic
 * @packageName : com.jing.magic.service.impl
 * @date : 2021/11/11 16:50
 * @description :
 */
@Service("novelService")
public class NovelServiceImpl extends ServiceImpl<NovelMapper, Novel> implements NovelService {

    private final Logger logger = LoggerFactory.getLogger(NovelServiceImpl.class);

    @Resource(name = "crawlingService")
    private CrawlingService crawlService;

    @Resource(name = "novelChapterService")
    private NovelChapterService chapterService;

    @Resource(name = "novelContentService")
    private NovelContentService contentService;

    @Override
    public R novels(NovelVo novel) {
        QueryWrapper<Novel> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        if (null != novel.getName()) {
            wrapper.like("name", novel.getName());
        }
        IPage<Novel> page = new Page<>(novel.getPageIndex(), novel.getPageSize());
        page = page(page, wrapper);
        // 批量回填当前页小说的章节数量
        fillChapterSize(page.getRecords());
        return R.ok(PageResult.of(page));
    }

    /**
     * 按小说 ID 分组统计章节数并回填到列表
     */
    private void fillChapterSize(List<Novel> novels) {
        if (CollectionUtils.isEmpty(novels)) {
            return;
        }
        List<Long> novelIds = novels.stream().map(Novel::getId).collect(Collectors.toList());
        QueryWrapper<NovelChapter> chapterWrapper = new QueryWrapper<>();
        chapterWrapper.select("novel_id", "count(1) as cnt")
                .in("novel_id", novelIds)
                .groupBy("novel_id");
        List<Map<String, Object>> countMaps = chapterService.listMaps(chapterWrapper);
        Map<Long, Long> sizeMap = countMaps.stream().collect(Collectors.toMap(
                m -> ((Number) m.get("novel_id")).longValue(),
                m -> ((Number) m.get("cnt")).longValue(),
                (a, b) -> a));
        for (Novel item : novels) {
            item.setChapterSize(sizeMap.getOrDefault(item.getId(), 0L));
        }
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public R<Void> batchDelete(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return R.ok();
        }
        removeBatchByIds(ids);

        QueryWrapper<NovelChapter> chapterWrapper = new QueryWrapper<>();
        chapterWrapper.select("id, novel_id");
        chapterWrapper.in("novel_id", ids);
        List<NovelChapter> chapters = chapterService.list(chapterWrapper);
        chapterService.remove(chapterWrapper);

        if (CollectionUtils.isEmpty(chapters)) {
            return R.ok();
        }

        List<Long> chapterId = chapters.stream().map(NovelChapter::getId).collect(Collectors.toList());
        QueryWrapper<NovelContent> contentWrapper = new QueryWrapper<>();
        contentWrapper.in("chapter_id", chapterId);
        contentService.remove(contentWrapper);
        return R.ok();
    }

    @Override
    public void download(Long novelId, HttpServletResponse response) {
        try {
            Novel novel = getById(novelId);
            if (null == novel) {
                return;
            }
            StringBuilder builder = new StringBuilder();
            QueryWrapper<NovelChapter> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("novel_id", novelId);
            queryWrapper.orderByAsc("id");
            List<NovelChapter> chapters = chapterService.list(queryWrapper);
            Map<Long, NovelContent> contentByChapterId = Collections.emptyMap();
            if (CollectionUtils.isNotEmpty(chapters)) {
                List<Long> chapterIds = chapters.stream().map(NovelChapter::getId).collect(Collectors.toList());
                QueryWrapper<NovelContent> contentQueryWrapper = new QueryWrapper<>();
                contentQueryWrapper.in("chapter_id", chapterIds);
                contentByChapterId = contentService.list(contentQueryWrapper).stream()
                        .filter(c -> c.getChapterId() != null)
                        .collect(Collectors.toMap(NovelContent::getChapterId, Function.identity(), (a, b) -> a));
            }
            for (NovelChapter ch : chapters) {
                NovelContent one = contentByChapterId.get(ch.getId());
                builder.append(ch.getName()).append("\n");
                if (one != null && StringUtils.isNotBlank(one.getContent())) {
                    builder.append(one.getContent()).append("\n\n");
                } else {
                    builder.append("\n");
                }
            }
            response.reset();
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition",
                    "attachment; filename=" + URLEncoder.encode(novel.getName() + ".txt", "UTF-8"));
            response.getOutputStream().write(builder.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void saveNovel(Long novelId, List<ChapterItem> chapters) {
        Assert.notNull(novelId, "小说ID不能为空");

        List<NovelChapter> novelChapters = new ArrayList<>();
        List<NovelContent> novelContents = new ArrayList<>();
        for (ChapterItem chapter : chapters) {
            NovelChapter novelChapter = new NovelChapter();
            novelChapters.add(novelChapter);

            long chapterId = IdWorker.getId();
            novelChapter.setId(chapterId);
            novelChapter.setNovelId(novelId);
            novelChapter.setName(chapter.getTitle());
            novelChapter.setPath(chapter.getUrl());

            // 如果内容错误，则设置为0，说明采集内容失败，需要重新采集
            if (Objects.nonNull(chapter.getContentError()) && StringUtils.isNotBlank(chapter.getContentError())) {
                novelChapter.setStatus(0);
                logger.error("章节内容采集失败，章节ID：{}，错误信息：{}", chapterId, chapter.getContentError());
                continue;
            }

            novelChapter.setStatus(1);
            NovelContent novelContent = new NovelContent();
            novelContent.setChapterId(chapterId);
            novelContent.setContent(chapter.getContent());
            novelContents.add(novelContent);
        }

        if (CollectionUtils.isNotEmpty(novelChapters)) {
            chapterService.saveBatch(novelChapters);
        }

        if (CollectionUtils.isNotEmpty(novelContents)) {
            contentService.saveBatch(novelContents);
        }
    }

    @Override
    public void singleContentCrawl(Long chapterId) {
        Assert.notNull(chapterId, "章节ID不能为空");
        NovelChapter chapter = chapterService.getById(chapterId);
        Assert.notNull(chapter, "章节不存在");
        ContentRequest request = new ContentRequest(
                chapter.getPath(), chapter.getContentStyle(), true, 20, false, true);

        ContentResponse content = crawlService.content(request);
        if (Objects.isNull(content) || StringUtils.isNotBlank(content.error())) {
            String err = content == null ? "采集返回空" : content.error();
            logger.error("章节内容抓取失败，章节ID：{}，错误信息：{}", chapterId, err);
            throw new BizException(ResultEnum.COLLECT_SERVER_ERROR.getCode(), err);
        }

        chapter.setStatus(1);

        NovelContent novelContent = new NovelContent(chapterId, content.content());

        chapterService.updateById(chapter);
        contentService.save(novelContent);
    }

}
