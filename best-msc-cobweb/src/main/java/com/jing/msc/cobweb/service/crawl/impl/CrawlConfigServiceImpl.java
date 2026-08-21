package com.jing.msc.cobweb.service.crawl.impl;

import com.alibaba.fastjson.util.ParameterizedTypeImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jing.common.core.base.ApiResponse;
import com.jing.common.core.enums.ResultEnum;
import com.jing.common.core.exception.CustomException;
import com.jing.common.core.util.JsonUtils;
import com.jing.common.core.util.SouthInterfaceUtils;
import com.jing.msc.cobweb.entity.book.Novel;
import com.jing.msc.cobweb.entity.crawl.CrawlConfig;
import com.jing.msc.cobweb.entity.crawl.dto.CrawlField;
import com.jing.msc.cobweb.entity.crawl.dto.CrawlSchema;
import com.jing.msc.cobweb.entity.crawl.dto.WebDataCollectConf;
import com.jing.msc.cobweb.entity.crawl.dto.WebDataExtraction;
import com.jing.msc.cobweb.entity.dto.book.NovelCrawl;
import com.jing.msc.cobweb.enums.crawl.DataType;
import com.jing.msc.cobweb.mapper.crawl.CrawlConfigMapper;
import com.jing.msc.cobweb.service.NovelService;
import com.jing.msc.cobweb.service.crawl.CrawlConfigService;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 爬取配置 服务实现类
 * </p>
 *
 * @author : jing
 * @since : 2024-12-18 11:35:10
 */
@Service(value = "crawlConfigService")
public class CrawlConfigServiceImpl extends ServiceImpl<CrawlConfigMapper, CrawlConfig> implements CrawlConfigService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource(name = "novelService")
    private NovelService novelService;

    @Value("${best-msc-py.url:''}")
    private String pythonServerUrl;

    @Value("${best_msc_collect.url:''}")
    private String bestMscCollectUrl;

    @Override
    public List<CrawlConfig> crawlConfigByNovelId(Long novelId) {
        if (Objects.isNull(novelId)) {
            return Collections.emptyList();
        }
        QueryWrapper<CrawlConfig> configWrapper = new QueryWrapper<>();
        configWrapper.eq("novel_id", novelId);
        List<CrawlConfig> list = list(configWrapper);
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        return list;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public List<Long> saveBatchConfig(List<CrawlConfig> configs) {
        Assert.notEmpty(configs, "配置信息不能为空");
        remove(new QueryWrapper<CrawlConfig>().eq("novel_id", configs.get(0).getNovelId()));
        boolean saveBatch = saveBatch(configs);
        if (!saveBatch) {
            throw new CustomException(ResultEnum.SQL_EXCEPTION.getCode(), "配置信息保存失败");
        }
        return configs.stream().map(CrawlConfig::getId).collect(Collectors.toList());
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void configCopy(Long novelId) {
        Assert.notNull(novelId, "小说ID不能为空");
        Novel copy = new Novel();
        copy.setId(null);
        copy.setName("新复制的小说");
        copy.setPath("http://xxxxx");
        boolean save = novelService.save(copy);
        Assert.isTrue(save, "小说复制失败");
        List<CrawlConfig> configs = crawlConfigByNovelId(novelId);
        configs.forEach(it -> {
            it.setId(null);
            it.setNovelId(copy.getId());
        });

        saveBatchConfig(configs);
    }

    @Override
    public <T> T crawl(Long targetId, String api, Type resultClass) {
        Assert.hasText(bestMscCollectUrl, "Best MSC Collect 服务地址不能为空");
        Assert.notNull(targetId, "目标ID不能为空");
        Assert.hasText(api, "API不能为空");
        Assert.notNull(resultClass, "结果类型不能为空");

        QueryWrapper<CrawlConfig> wrapper = new QueryWrapper<>();
        wrapper.eq("novel_id", targetId);
        List<CrawlConfig> list = list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            throw new CustomException(ResultEnum.PARAM_ERROR.getCode(), "配置信息不存在");
        }


        ApiResponse<T> resp = SouthInterfaceUtils.sendHttpPostWithJson(bestMscCollectUrl + api, null, targetId, resultClass);


        return null;
    }

    @Override
    public <T> T crawl(Novel target, String api, Class<T> clazz) {
        Assert.hasText(bestMscCollectUrl, "Best MSC Collect 服务地址不能为空");
        Assert.notNull(target, "采集目标不能为空");
        Assert.hasText(api, "API不能为空");
        Assert.notNull(clazz, "结果类型不能为空");

        QueryWrapper<CrawlConfig> wrapper = new QueryWrapper<>();
        wrapper.eq("novel_id", target.getId());
        List<CrawlConfig> list = list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            throw new CustomException(ResultEnum.PARAM_ERROR.getCode(), "配置信息不存在");
        }

        WebDataCollectConf chapterConf = new WebDataCollectConf();
        list.stream()
                .filter(it -> DataType.NOVEL_CHAPTER.equals(it.getType()))
                .findFirst()
                .ifPresent(it -> {
                    chapterConf.setUrl(target.getPath());
                    chapterConf.setDataField("chapters");

                    List<CrawlField> fields = it.getFields();
                    if (CollectionUtils.isEmpty(fields)) {
                        throw new CustomException(ResultEnum.PARAM_ERROR.getCode(), "数据提取字段信息不存在");
                    }
                    chapterConf.setDataExtraction(fields.stream().map(field -> {
                        WebDataExtraction extraction = new WebDataExtraction();
                        extraction.setField(field.getName());
                        extraction.setUnique(field.getUnique());
                        extraction.setMethod(field.getType());
                        extraction.setSelector(it.getBaseSelector() + field.getSelector());
                        extraction.setAttribute(field.getAttribute());
                        return extraction;
                    }).collect(Collectors.toList()));
                });

        WebDataCollectConf contentConf = new WebDataCollectConf();
        list.stream()
                .filter(it -> DataType.NOVEL_CONTENT.equals(it.getType()))
                .findFirst()
                .ifPresent(it -> {
                    contentConf.setUrl("path");
                    contentConf.setDataField("contents");
                    contentConf.setNextPageSelector(null);
                    contentConf.setActions(null);

                    WebDataExtraction extraction = new WebDataExtraction();
                    extraction.setField("content");
                    extraction.setMethod("text");
                    extraction.setSelector(it.getBaseSelector());

                    contentConf.setDataExtraction(Collections.singletonList(extraction));
                });

        chapterConf.setLowerLevelPageConfig(Collections.singletonList(contentConf));

        ParameterizedType inner = new ParameterizedTypeImpl(new Type[]{NovelCrawl.class}, null, ApiResponse.class);
        ApiResponse<T> resp = SouthInterfaceUtils.sendHttpPostWithJson(bestMscCollectUrl + api, null,
                Collections.singletonList(chapterConf), inner);
        Assert.isTrue(resp.getCode() == 200, "数据采集失败");
        logger.info("数据采集成功，\n {}", JsonUtils.toJson(resp.getData()));
        return resp.getData();
    }


    @Override
    public <T> T crawl(String api, CrawlSchema schema, Type resultClass) {
        Assert.notNull(schema, "爬取策略不能为空");
        Assert.hasText(pythonServerUrl, "Python服务地址不能为空");
        try {
            ApiResponse<T> resp = SouthInterfaceUtils.sendHttpPostWithJson(pythonServerUrl + api, null, schema, resultClass);
            Assert.isTrue(resp.getCode() == 200, "爬取失败");
            return resp.getData();
        } catch (Exception e) {
            logger.error("爬取失败", e);
        }
        return null;
    }

    @Override
    public <T> T crawl(String api, WebDataCollectConf conf, Type resultClass) {
        Assert.hasText(bestMscCollectUrl, "Best MSC Collect 服务地址不能为空");
        Assert.hasText(api, "API不能为空");
        Assert.notNull(conf, "配置信息不能为空");

        ApiResponse<T> resp = SouthInterfaceUtils.sendHttpPostWithJson(bestMscCollectUrl + api, null, conf, resultClass);
        if (!resp.getSuccess()){
            throw new CustomException(ResultEnum.UNKNOWN_ERROR.getCode(), "数据采集失败");
        }

        if (Objects.isNull(resp.getData())) {
            return null;
        }
        return resp.getData();
    }


}
