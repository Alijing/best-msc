package com.jing.msc.cobweb.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.jing.msc.cobweb.common.R;
import com.jing.msc.cobweb.entity.NovelCrawlConfig;
import com.jing.msc.cobweb.entity.book.Novel;
import com.jing.msc.cobweb.entity.vo.CrawlConfigOld;
import com.jing.msc.cobweb.service.CrawlingService;
import com.jing.msc.cobweb.service.NovelChapterService;
import com.jing.msc.cobweb.service.NovelCrawlConfigService;
import com.jing.msc.cobweb.service.NovelService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author : jing
 * @projectName : magic
 * @packageName : com.jing.magic.service.impl
 * @date : 2021/11/12 10:19
 * @description :
 */
@Service("crawlingService")
public class CrawlingServiceImpl implements CrawlingService {

    private final Logger logger = LoggerFactory.getLogger(NovelServiceImpl.class);

    @Autowired
    private NovelService novelService;

    @Autowired
    private NovelChapterService chapterService;

    @Autowired
    private NovelCrawlConfigService crawlConfigService;

    @Override
    public NovelCrawlConfig crawlConfigByNovelId(Long novelId) {
        if (novelId == null) {
            return null;
        }
        QueryWrapper<NovelCrawlConfig> configWrapper = new QueryWrapper<>();
        configWrapper.eq("novel_id", novelId);
        return crawlConfigService.getOne(configWrapper);
    }

    @Override
    public R<Boolean> saveOrUpdateConfig(CrawlConfigOld config) {
        try {
            Novel novel = BeanUtil.copyProperties(config, Novel.class);
            novel.setId(config.getNovelId());
            boolean update = novelService.saveOrUpdate(novel);
            if (!update) {
                return R.fail("保存失败");
            }

            NovelCrawlConfig crawlConfig = BeanUtil.copyProperties(config, NovelCrawlConfig.class);
            update = crawlConfigService.saveOrUpdate(crawlConfig);
            return R.ok(update);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return R.fail(e.getMessage());
        }
    }

    @Override
    public boolean configCopy(Long novelId) {
        Novel byId = novelService.getById(novelId);
        byId.setId(null);
        byId.setName("新复制的小说");
        byId.setPath("http://xxxxx");
        boolean save = novelService.save(byId);
        if (!save) {
            return false;
        }
        NovelCrawlConfig config = crawlConfigByNovelId(novelId);
        config.setNovelId(byId.getId());
        config.setStatus(0);
        return crawlConfigService.save(config);
    }

}
