package com.jing.msc.cobweb.service.video;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.jing.msc.cobweb.entity.video.VideoTaste;
import com.jing.msc.cobweb.vo.video.VideoTasteQueryRet;
import com.jing.msc.cobweb.vo.video.VideoTasteUpdate;

import java.util.List;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author : jing
 * @since : 2024-10-25 10:01:03
 */
public interface VideoTasteService extends IService<VideoTaste> {


    /**
     * 查询所有 Taste 视频列表
     *
     * @param keyword 搜索关键字
     * @param performer  演员
     * @param rating 评分
     * @param status 状态，0：未下载，1：已下载，2：已观看
     * @param current 页码
     * @param size 每页数量
     * @param gmtCreate 创建时间
     * @return {@link List }<{@link VideoTasteQueryRet }>
     */
    IPage<VideoTasteQueryRet> tastes(
            String keyword,
            Long performer,
            Integer rating,
            Integer status,
            Integer current,
            Integer size,
            List<String> gmtCreate
    );

    /**
     * 新增或编辑 Taste 视频信息
     *
     * @param video 视频信息
     */
    boolean updateInfo(VideoTasteUpdate video);

    /**
     * 获取 Taste 视频详情
     *
     * @param id  id
     * @return {@link VideoTasteUpdate }
     */
    VideoTasteUpdate tasteInfo(Long id);

    /**
     * 校验 Taste 车牌号 是否唯一
     *
     * @param id     id
     * @param number 车牌号
     * @return boolean
     */
    boolean numberValid(Long id, String number);

    /**
     * 预览部分图片，的视频预览实现
     *
     * @param id id
     */
    List<String> preview(Long id);

    /**
     * 修改 Taste 视频状态（按当前状态推进到下一状态）
     *
     * @param id id
     * @return 是否成功
     */
    boolean updateStatus(Long id);

}
