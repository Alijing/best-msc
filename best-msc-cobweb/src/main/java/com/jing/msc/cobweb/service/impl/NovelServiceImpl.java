package com.jing.msc.cobweb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Assert;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jing.common.core.base.R;
import com.jing.common.core.enums.ResultEnum;
import com.jing.common.core.exception.BizException;
import com.jing.msc.cobweb.common.PageResult;
import com.jing.msc.cobweb.dto.crawl.ChapterItem;
import com.jing.msc.cobweb.dto.crawl.ContentRequest;
import com.jing.msc.cobweb.dto.crawl.ContentResponse;
import com.jing.msc.cobweb.entity.NovelChapter;
import com.jing.msc.cobweb.entity.NovelContent;
import com.jing.msc.cobweb.entity.book.Novel;
import com.jing.msc.cobweb.mapper.NovelMapper;
import com.jing.msc.cobweb.service.CrawlingService;
import com.jing.msc.cobweb.service.NovelChapterService;
import com.jing.msc.cobweb.service.NovelContentService;
import com.jing.msc.cobweb.service.NovelService;
import com.jing.msc.cobweb.vo.NovelVo;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author : jing
 * @projectName : magic
 * @packageName : com.jing.magic.service.impl
 * @date : 2021/11/11 16:50
 * @description :
 */
@Service("novelService")
@Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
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
        return R.ok(PageResult.of(page));
    }

    @Override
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
            for (NovelChapter ch : chapters) {
                QueryWrapper<NovelContent> contentQueryWrapper = new QueryWrapper<>();
                contentQueryWrapper.eq("chapter_id", ch.getId());
                NovelContent one = contentService.getOne(contentQueryWrapper);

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
        ContentRequest request = new ContentRequest();
        request.setUrl(chapter.getPath());
        request.setContentSelector(chapter.getContentStyle());
        request.setFollowPagination(true);
        request.setMaxPages(20);
        request.setUsePlaywright(false);
        request.setClean(true);

        ContentResponse content = crawlService.content(request);
        if (Objects.isNull(content) || StringUtils.isBlank(content.getError())) {
            logger.error("章节内容抓取失败，章节ID：{}，错误信息：{}", chapterId, content.getError());
            throw new BizException(ResultEnum.COLLECT_SERVER_ERROR.getCode(), content.getError());
        }

        chapter.setStatus(1);

        NovelContent novelContent = new NovelContent(chapterId, content.getContent());

        chapterService.updateById(chapter);
        contentService.save(novelContent);
    }

}
