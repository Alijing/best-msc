package com.jing.msc.cobweb.service.impl;

import com.alibaba.fastjson.util.ParameterizedTypeImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Assert;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jing.common.core.base.ApiResponse;
import com.jing.common.core.enums.ResultEnum;
import com.jing.common.core.exception.CustomException;
import com.jing.common.core.util.StringUtils;
import com.jing.msc.cobweb.common.PageResult;
import com.jing.msc.cobweb.common.R;
import com.jing.msc.cobweb.entity.NovelChapter;
import com.jing.msc.cobweb.entity.NovelContent;
import com.jing.msc.cobweb.entity.NovelCrawlConfig;
import com.jing.msc.cobweb.entity.book.Novel;
import com.jing.msc.cobweb.entity.crawl.CrawlConfig;
import com.jing.msc.cobweb.entity.crawl.dto.CrawlSchema;
import com.jing.msc.cobweb.entity.socket.InfoText;
import com.jing.msc.cobweb.entity.vo.NovelVo;
import com.jing.msc.cobweb.enums.crawl.DataType;
import com.jing.msc.cobweb.mapper.NovelMapper;
import com.jing.msc.cobweb.service.NovelChapterService;
import com.jing.msc.cobweb.service.NovelContentService;
import com.jing.msc.cobweb.service.NovelCrawlConfigService;
import com.jing.msc.cobweb.service.NovelService;
import com.jing.msc.cobweb.service.crawl.CrawlConfigService;
import com.jing.msc.cobweb.util.NumberChangeUtil;
import com.jing.msc.cobweb.util.UserUtil;
import com.jing.msc.cobweb.util.WebsocketUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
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

    @Resource(name = "crawlConfigService")
    private CrawlConfigService crawlService;

    @Autowired
    private NovelCrawlConfigService crawlConfigService;

    @Autowired
    private NovelChapterService chapterService;

    @Autowired
    private NovelContentService contentService;

    @Resource
    private ThreadPoolTaskExecutor taskExecutor;

    /**
     * 正在爬取的线程
     */
    private static final Map<Long, Future<?>> CRAWLING = new ConcurrentHashMap<>();

    /**
     * 章节名称正则
     */
    private static final String CHAPTER_REGEX = "第\\d+章[\\u4e00-\\u9fa5]+";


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
    public R batchDelete(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return R.ok();
        }
        removeBatchByIds(ids);

        QueryWrapper<NovelCrawlConfig> configWrapper = new QueryWrapper<>();
        configWrapper.in("novel_id", ids);
        crawlConfigService.remove(configWrapper);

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
            List<NovelChapter> chapters = chapterService.list(queryWrapper);
            for (NovelChapter ch : chapters) {
                QueryWrapper<NovelContent> contentQueryWrapper = new QueryWrapper<>();
                contentQueryWrapper.eq("chapter_id", ch.getId());
                NovelContent one = contentService.getOne(contentQueryWrapper);

                logger.info("原章节内容 : {}", one.getContent());
                List<String> matches = new ArrayList<>();
                String content = extractAndReplace(CHAPTER_REGEX, one.getContent(), matches);
                logger.info("匹配到的章节名称 : {}", matches);
                logger.info("处理后章节内容 : {}", content);
                builder.append(ch.getName()).append("\n");

                builder.append(one.getContent()).append("\n\n");
                break;
            }
            response.reset();
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(novel.getName() + ".txt", "UTF-8"));
            response.getOutputStream().write(builder.toString().getBytes(StandardCharsets.UTF_8));
        } catch (
                IOException e) {
            logger.error(e.getMessage(), e);
        }
    }

    /**
     * 提取字符串中所有符合正则表达式的内容，并将匹配的内容替换为空字符串
     *
     * @param regex   正则表达式
     * @param content 输入字符串
     * @param matches 匹配到的子字符串
     * @return 符合正则表达式的所有子字符串
     */
    public static String extractAndReplace(String regex, String content, List<String> matches) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(content);

        // 用于构建最终结果
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            matches.add(matcher.group());
            // 替换为空字符串
            matcher.appendReplacement(result, "");
        }

        // 添加剩余未匹配的部分
        matcher.appendTail(result);
        return result.toString();
    }

    @Override
    public Integer crawlChapter(Long novelId) throws MalformedURLException {
        Assert.notNull(novelId, "小说ID不能为空");
        Novel novel = getById(novelId);
        Assert.notNull(novel, "小说不存在");
        Assert.notNull(novel.getPath(), "小说路径不能为空");

        ParameterizedType inner = new ParameterizedTypeImpl(new Type[]{NovelChapter.class}, null, List.class);
        ParameterizedType outer = new ParameterizedTypeImpl(new Type[]{inner}, null, ApiResponse.class);
        List<NovelChapter> chapters = crawlService.crawl("/api/v1/crawl", getCrawlSchema(novelId, novel.getPath(), DataType.NOVEL_CHAPTER), outer);
        if (CollectionUtils.isEmpty(chapters)) {
            return 0;
        }

        URL url = new URL(novel.getPath());

        QueryWrapper<NovelChapter> chapterWrapper = new QueryWrapper<>();
        chapterWrapper.eq("novel_id", novelId);
        chapterService.remove(chapterWrapper);

        int idx = 1;

        Iterator<NovelChapter> iterator = chapters.iterator();
        while (iterator.hasNext()) {
            NovelChapter next = iterator.next();
            if (!next.getPath().contains("/")) {
                iterator.remove();
                continue;
            }

            if (!(next.getPath().startsWith("http") || next.getPath().startsWith("https"))) {
                next.setPath(url.getProtocol() + "://" + url.getHost() + next.getPath());
            }
            next.setNovelId(novelId);
            next.setStatus(0);

            String name = next.getName().replaceAll("\\[", "")
                    .replaceAll("]", "")
                    .replaceAll("【", "")
                    .replaceAll("】", "")
                    .replaceAll("\\(", "")
                    .replaceAll("\\)", "");
            String cpr = "第" + NumberChangeUtil.digital2Chinese(idx) + "章 ";
            idx++;
            if (name.contains(cpr)) {
                continue;
            }
            next.setName(cpr + name);
        }

        chapterService.saveBatch(chapters);
        return chapters.size();
    }

    @Override
    public void crawlContent(Long novelId) {
        Assert.notNull(novelId, "小说ID不能为空");
        if (CRAWLING.containsKey(novelId)) {
            throw new CustomException(ResultEnum.TASK_EXECUTING);
        }

        QueryWrapper<NovelChapter> chapterWrapper = new QueryWrapper<>();
        chapterWrapper.eq("novel_id", novelId);
        chapterWrapper.eq("status", 0);
        List<NovelChapter> chapters = chapterService.list(chapterWrapper);
        Assert.notEmpty(chapters, "没有可拉取的章节");

        List<NovelContent> contents = new ArrayList<>();
        List<Long> crawled = new ArrayList<>();
        ParameterizedType outer = new ParameterizedTypeImpl(new Type[]{String.class}, null, ApiResponse.class);
        CrawlSchema crawlSchema = getCrawlSchema(novelId, null, DataType.NOVEL_CONTENT);

        String account = UserUtil.getUserAccount();

        Future<?> submit = taskExecutor.submit(() -> {
            int success = 0;
            for (NovelChapter it : chapters) {
                crawlSchema.setUrl(it.getPath());
                String content = crawlService.crawl("/api/v1/crawl/basic", crawlSchema, outer);
                if (StringUtils.isBlank(content)) {
                    continue;
                }
                success += 1;
                logger.info("拉取成功章节 : {}", it.getName());

                contents.add(new NovelContent(it.getId(), content));
                crawled.add(it.getId());

                sendProgress(novelId, success, account);

                if (contents.size() < 10) {
                    continue;
                }

                contentService.saveBatch(contents);

                UpdateWrapper<NovelChapter> updateWrapper = new UpdateWrapper<>();
                updateWrapper.set("status", 1);
                updateWrapper.in("id", crawled);
                chapterService.update(updateWrapper);

                contents.clear();
                crawled.clear();
            }

            if (CollectionUtils.isEmpty(contents) || CollectionUtils.isEmpty(crawled)) {
                logger.info("无可拉取的章节 : {}", success);
                CRAWLING.remove(novelId);
                return;
            }
            contentService.saveBatch(contents);

            UpdateWrapper<NovelChapter> updateWrapper = new UpdateWrapper<>();
            updateWrapper.set("status", 1);
            updateWrapper.in("id", crawled);
            chapterService.update(updateWrapper);

            logger.info("章节拉取完成 : {}", success);
            CRAWLING.remove(novelId);
        });
        CRAWLING.put(novelId, submit);
    }

    @Override
    public void crawl(Long novelId) {
        Assert.notNull(novelId, "小说ID不能为空");
        Novel novel = getById(novelId);
        Assert.notNull(novel, "小说不存在");
        crawlService.crawl(novel, "/api/novel/crawl", Novel.class);
    }

    @Override
    public void cancelCrawl(Long novelId) {
        if (Objects.isNull(novelId)) {
            return;
        }
        Future<?> future = CRAWLING.get(novelId);
        if (Objects.isNull(future)) {
            return;
        }
        future.cancel(true);
        CRAWLING.remove(novelId);
    }

    private void sendProgress(long novelId, int success, String account) {
        if (StringUtils.isBlank(account)) {
            return;
        }
        InfoText infoText = new InfoText();
        infoText.setTitle("内容获取进度");
        infoText.setMessage(novelId + "_" + success);
        infoText.setRecipientId(account);
        infoText.setSendTime(LocalDateTime.now());
        infoText.setLatestReceiveTime(LocalDateTime.now().plusHours(1));
        WebsocketUtil.sendMessage(account, infoText, 0);
    }


    private CrawlSchema getCrawlSchema(Long novelId, String path, DataType type) {
        Assert.notNull(novelId, "目标小说Id不能为空");

        QueryWrapper<CrawlConfig> wrapper = new QueryWrapper<>();
        wrapper.eq("novel_id", novelId);
        wrapper.eq("type", type.getValue());
        CrawlConfig config = crawlService.getOne(wrapper);
        Assert.notNull(config, "配置信息为空");

        CrawlSchema schema = new CrawlSchema();
        schema.setUrl(path);
        schema.setMode(config.getMode().getValue());
        schema.setName(config.getName());
        schema.setBaseSelector(config.getBaseSelector());
        schema.setFields(config.getFields());

        return schema;
    }

}
