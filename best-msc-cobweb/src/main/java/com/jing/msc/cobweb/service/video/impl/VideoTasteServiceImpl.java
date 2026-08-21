package com.jing.msc.cobweb.service.video.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.util.ParameterizedTypeImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jing.common.core.base.ApiResponse;
import com.jing.common.core.enums.ResultEnum;
import com.jing.common.core.exception.CustomException;
import com.jing.common.core.util.StringUtils;
import com.jing.msc.cobweb.entity.crawl.dto.WebDataAction;
import com.jing.msc.cobweb.entity.crawl.dto.WebDataCollectConf;
import com.jing.msc.cobweb.entity.crawl.dto.WebDataExtraction;
import com.jing.msc.cobweb.entity.dto.video.VideoPreview;
import com.jing.msc.cobweb.entity.video.TastePerformerRef;
import com.jing.msc.cobweb.entity.video.VideoTaste;
import com.jing.msc.cobweb.entity.video.vo.VideoTasteQueryRet;
import com.jing.msc.cobweb.entity.video.vo.VideoTasteUpdate;
import com.jing.msc.cobweb.mapper.video.VideoTasteMapper;
import com.jing.msc.cobweb.service.crawl.CrawlConfigService;
import com.jing.msc.cobweb.service.video.TastePerformerRefService;
import com.jing.msc.cobweb.service.video.VideoTasteService;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author : jing
 * @since : 2024-10-25 10:01:03
 */
@Service(value = "videoTasteService")
public class VideoTasteServiceImpl extends ServiceImpl<VideoTasteMapper, VideoTaste> implements VideoTasteService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource(name = "crawlConfigService")
    private CrawlConfigService crawlService;

    @Resource(name = "tastePerformerRefService")
    private TastePerformerRefService refService;

    @Override
    public IPage<VideoTasteQueryRet> tastes(String number, Long performer, Integer rating, Integer status, Integer current,
                                            Integer size, List<String> gmtCreate) {
        IPage<VideoTasteQueryRet> page = new Page<>(current, size);
        List<VideoTasteQueryRet> tastes = baseMapper.tastes(page, number, performer, rating, status, gmtCreate);
        page.setRecords(tastes);
        return page;
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.NESTED)
    public boolean updateInfo(VideoTasteUpdate video) {
        Assert.notNull(video, "参数不能为空");
        Assert.notEmpty(video.getPerformer(), "演员不能为空");

        video.setNumber(video.getNumber().toUpperCase(Locale.ROOT));
        VideoTaste taste = BeanUtil.copyProperties(video, VideoTaste.class, "performer");

        boolean update;
        if (Objects.nonNull(video.getId())) {
            update = updateById(taste);
        } else {
            update = save(taste);
        }
        if (!update) {
            throw new CustomException(ResultEnum.SQL_EXCEPTION);
        }
        return refService.batchSave(taste.getId(), video.getPerformer());
    }

    @Override
    public VideoTasteUpdate tasteInfo(Long id) {
        Assert.notNull(id, "ID不能为空");
        VideoTaste byId = getById(id);
        if (Objects.isNull(byId)) {
            throw new CustomException(ResultEnum.DATA_NOT_EXIST);
        }
        VideoTasteUpdate tasteUpdate = BeanUtil.copyProperties(byId, VideoTasteUpdate.class, "status");
        tasteUpdate.setStatus(byId.getStatus().getValue());

        QueryWrapper<TastePerformerRef> query = new QueryWrapper<>();
        query.eq("taste_id", id);
        List<TastePerformerRef> list = refService.list(query);
        tasteUpdate.setPerformer(list.stream().map(TastePerformerRef::getPerformerId).collect(Collectors.toList()));
        return tasteUpdate;
    }

    @Override
    public boolean numberValid(Long id, String number) {
        QueryWrapper<VideoTaste> query = new QueryWrapper<>();
        if (Objects.nonNull(id)) {
            VideoTaste byId = getById(id);
            if (Objects.nonNull(byId) && StringUtils.equalsIgnoreCase(byId.getNumber(), number)) {
                return true;
            } else {
                query.eq("number", number);
                return count(query) == 0;
            }
        }
        query.eq("number", number);
        return count(query) == 0;
    }

    @Override
    public List<String> preview(Long id) {
        Assert.notNull(id, "ID不能为空");
        VideoTaste video = getById(id);
        Assert.notNull(video, "视频不存在");

        if (Objects.isNull(video.getMagnetUri())) {
            throw new CustomException(ResultEnum.PARAM_ERROR.getCode(), "请上传BT链接或下载口令");
        }

        if (CollectionUtils.isNotEmpty(video.getPreviewImg())) {
            return video.getPreviewImg();
        }

        WebDataCollectConf collectConf = getWebDataCollectConf(video);

        ParameterizedType inner = new ParameterizedTypeImpl(new Type[]{VideoPreview.class}, null, ApiResponse.class);
        VideoPreview videoPreview = crawlService.crawl("/api/video/preview", collectConf, inner);
        if (Objects.isNull(videoPreview)) {
            return Collections.emptyList();
        }

        List<String> collect = videoPreview.getVideoPreview()
                .stream()
                .map(VideoPreview.VideoPreviewImage::getImageUrls)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());
        video.setPreviewImg(collect);
        updateById(video);
        return collect;
    }

    private static @javax.validation.constraints.NotNull WebDataCollectConf getWebDataCollectConf(VideoTaste video) {
        WebDataCollectConf collectConf = new WebDataCollectConf();
        collectConf.setDataField("videoPreview");

        WebDataAction fillAction = new WebDataAction("fill", ".magnet-input", video.getMagnetUri());
        WebDataAction clickAction = new WebDataAction("click", ".preview-button", null);
        collectConf.setActions(Arrays.asList(fillAction, clickAction));

        WebDataExtraction extraction = new WebDataExtraction();
        extraction.setField("imageUrls");
        extraction.setMethod("attribute");
        extraction.setSelector(".thumb-item img");
        extraction.setAttribute("src");
        collectConf.setDataExtraction(Collections.singletonList(extraction));
        return collectConf;
    }

}
