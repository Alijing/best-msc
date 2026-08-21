package com.jing.msc.cobweb.mapper.video;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jing.msc.cobweb.entity.video.VideoTaste;
import com.jing.msc.cobweb.entity.video.vo.VideoTasteQueryRet;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 * @author : jing
 * @since : 2024-10-25 10:01:03
 */
public interface VideoTasteMapper extends BaseMapper<VideoTaste> {

    /**
     * 查询所有 Taste 视频列表
     *
     * @param page 分页
     * @param number 车牌号
     * @param performer  演员
     * @param rating 评分
     * @param status 状态，0：未下载，1：已下载，2：已观看
     * @param gmtCreate 创建时间
     * @return {@link List }<{@link VideoTasteQueryRet }>
     */
    List<VideoTasteQueryRet> tastes(
            IPage<VideoTasteQueryRet> page,
            @Param("number") String number,
            @Param("performer") Long performer,
            @Param("rating") Integer rating,
            @Param("status") Integer status,
            @Param("gmtCreate") List<String> gmtCreate
    );

}
