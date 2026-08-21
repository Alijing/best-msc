package com.jing.msc.cobweb.service.video.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jing.msc.cobweb.entity.video.TastePerformerRef;
import com.jing.msc.cobweb.mapper.video.TastePerformerRefMapper;
import com.jing.msc.cobweb.service.video.TastePerformerRefService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 视频演员关联表 服务实现类
 * </p>
 *
 * @author : jing
 * @since : 2026-05-26
 */
@Service(value = "tastePerformerRefService")
public class TastePerformerRefServiceImpl extends ServiceImpl<TastePerformerRefMapper, TastePerformerRef> implements TastePerformerRefService {

    @Override
    public List<Long> getPerformerIdsByTasteId(Long tasteId) {
        Assert.notNull(tasteId, "视频ID不能为空");
        QueryWrapper<TastePerformerRef> query = new QueryWrapper<>();
        query.eq("taste_id", tasteId);
        List<TastePerformerRef> list = list(query);
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        return list.stream()
                .map(TastePerformerRef::getPerformerId)
                .collect(Collectors.toList());
    }

    @Override
    public List<Long> getTasteIdsByPerformerId(Long performerId) {
        Assert.notNull(performerId, "演员ID不能为空");
        QueryWrapper<TastePerformerRef> query = new QueryWrapper<>();
        query.eq("performer_id", performerId);
        List<TastePerformerRef> list = list(query);
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        return list.stream()
                .map(TastePerformerRef::getTasteId)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.NESTED)
    public boolean batchSave(Long tasteId, List<Long> performerIds) {
        Assert.notNull(tasteId, "视频ID不能为空");
        if (CollectionUtils.isEmpty(performerIds)) {
            return false;
        }

        // 先删除原有的关联关系
        QueryWrapper<TastePerformerRef> deleteQuery = new QueryWrapper<>();
        deleteQuery.eq("taste_id", tasteId);
        remove(deleteQuery);

        // 批量保存新的关联关系
        List<TastePerformerRef> refs = performerIds.stream()
                .map(performerId -> new TastePerformerRef(null, tasteId, performerId))
                .collect(Collectors.toList());
        return saveBatch(refs);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.NESTED)
    public void deleteByTasteId(Long tasteId) {
        Assert.notNull(tasteId, "视频ID不能为空");
        QueryWrapper<TastePerformerRef> query = new QueryWrapper<>();
        query.eq("taste_id", tasteId);
        remove(query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.NESTED)
    public void deleteByPerformerId(Long performerId) {
        Assert.notNull(performerId, "演员ID不能为空");
        QueryWrapper<TastePerformerRef> query = new QueryWrapper<>();
        query.eq("performer_id", performerId);
        remove(query);
    }

}