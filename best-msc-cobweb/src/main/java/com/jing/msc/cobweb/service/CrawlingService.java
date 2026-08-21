package com.jing.msc.cobweb.service;

import com.jing.msc.cobweb.common.R;
import com.jing.msc.cobweb.entity.NovelCrawlConfig;
import com.jing.msc.cobweb.entity.vo.CrawlConfigOld;

/**
 * @author : jing
 * @projectName : magic
 * @packageName : com.jing.magic.service
 * @date : 2021/11/12 10:19
 * @description :
 */
@Deprecated
public interface CrawlingService {
    /**
     * 通过小说Id 获取爬取配置信息
     *
     * @param novelId 小说Id
     * @return 爬取配置信息
     * @author jing
     * @date 2023/3/31 10:32
     */
    NovelCrawlConfig crawlConfigByNovelId(Long novelId);

    /**
     * 新增或编辑小说信息
     *
     * @param config 配置信息
     * @return ID
     * @author jing
     * @date 2022/4/21 15:24
     */
    R<Boolean> saveOrUpdateConfig(CrawlConfigOld config);

    /**
     * 通过小说Id 复制爬取配置信息
     *
     * @param novelId 小说Id
     * @return j结果
     * @author jing
     * @date 2023/3/31 10:39
     */
    boolean configCopy(Long novelId);


}
