package com.jing.msc.cobweb.service.video.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.jing.common.core.enums.ResultEnum;
import com.jing.common.core.exception.BizException;
import com.jing.common.core.util.StringUtils;
import com.jing.msc.cobweb.dto.video.WhatsLinkRet;
import com.jing.msc.cobweb.entity.video.TastePerformerRef;
import com.jing.msc.cobweb.entity.video.VideoTaste;
import com.jing.msc.cobweb.enums.video.VideoStatusEnum;
import com.jing.msc.cobweb.vo.video.VideoTasteQueryRet;
import com.jing.msc.cobweb.vo.video.VideoTasteUpdate;
import com.jing.msc.cobweb.mapper.video.VideoTasteMapper;
import com.jing.msc.cobweb.service.video.TastePerformerRefService;
import com.jing.msc.cobweb.service.video.VideoTasteService;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.web.client.RestClient;

import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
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

    @Resource(name = "tastePerformerRefService")
    private TastePerformerRefService refService;

    private final RestClient whatsLinkRestClient;

    public VideoTasteServiceImpl(@Qualifier("whatsLinkRestClient") RestClient whatsLinkRestClient) {
        this.whatsLinkRestClient = whatsLinkRestClient;
    }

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

        int indexOf = taste.getMagnetUri().indexOf("&");
        String magnetUri = indexOf == -1 ? taste.getMagnetUri() : taste.getMagnetUri().substring(0, indexOf);
        taste.setMagnetUri(magnetUri);

        boolean update;
        if (Objects.nonNull(video.getId())) {
            update = updateById(taste);
        } else {
            update = save(taste);
        }
        if (!update) {
            throw new BizException(ResultEnum.SQL_EXCEPTION);
        }
        return refService.batchSave(taste.getId(), video.getPerformer());
    }

    @Override
    public VideoTasteUpdate tasteInfo(Long id) {
        Assert.notNull(id, "ID不能为空");
        VideoTaste byId = getById(id);
        if (Objects.isNull(byId)) {
            throw new BizException(ResultEnum.DATA_NOT_EXIST);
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
            throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "请上传BT链接或下载口令");
        }

        if (CollectionUtils.isNotEmpty(video.getPreviewImg())) {
            return video.getPreviewImg();
        }

        WhatsLinkRet resp = whatsLinkRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/v1/link")
                        .queryParam("url", video.getMagnetUri())
                        .build())
                .retrieve()
                .body(WhatsLinkRet.class);
        logger.info("whats link resp: {}", resp);

        if (Objects.nonNull(resp) && CollectionUtils.isNotEmpty(resp.getScreenshots())) {

            List<String> collect = resp.getScreenshots()
                    .stream()
                    .map(WhatsLinkRet.Screenshot::getScreenshot)
                    .filter(StringUtils::isNotBlank)
                    .collect(Collectors.toList());
            video.setPreviewImg(collect);
            updateById(video);
            return collect;
        }

        return Collections.emptyList();
    }

    @Override
    public boolean updateStatus(Long id) {
        Assert.notNull(id, "ID不能为空");
        VideoTaste video = getById(id);
        if (Objects.isNull(video)) {
            throw new BizException(ResultEnum.DATA_NOT_EXIST);
        }
        VideoStatusEnum current = Objects.isNull(video.getStatus()) ? VideoStatusEnum.NOT_DOWNLOADED : video.getStatus();
        video.setStatus(current.next());
        return updateById(video);
    }

}
