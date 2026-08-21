package com.jing.msc.cobweb.service.video;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jing.msc.cobweb.entity.video.TastePerformerRef;

import java.util.List;

/**
 * <p>
 * 视频演员关联表 服务类
 * </p>
 *
 * @author : jing
 * @since : 2026-05-26
 */
public interface TastePerformerRefService extends IService<TastePerformerRef> {

    /**
     * 根据视频ID查询演员ID列表
     *
     * @param tasteId 视频ID
     * @return {@link List }<{@link Long }> 演员ID列表
     */
    List<Long> getPerformerIdsByTasteId(Long tasteId);

    /**
     * 根据演员ID查询视频ID列表
     *
     * @param performerId 演员ID
     * @return {@link List }<{@link Long }> 视频ID列表
     */
    List<Long> getTasteIdsByPerformerId(Long performerId);

    /**
     * 批量保存视频演员关联关系
     *
     * @param tasteId 视频ID
     * @param performerIds 演员ID列表
     */
    boolean batchSave(Long tasteId, List<Long> performerIds);

    /**
     * 删除视频的演员关联关系
     *
     * @param tasteId 视频ID
     */
    void deleteByTasteId(Long tasteId);

    /**
     * 删除演员的视频关联关系
     *
     * @param performerId 演员ID
     */
    void deleteByPerformerId(Long performerId);

}