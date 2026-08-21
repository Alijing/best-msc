package com.jing.msc.cobweb.service.video;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jing.msc.cobweb.entity.sys.vo.DictNode;
import com.jing.msc.cobweb.entity.video.VideoPerformer;

import java.util.List;

/**
 * @author : jing 
 * @since : 2026/4/3 14:28
 */
public interface VideoPerformerService extends IService<VideoPerformer> {

    /**
     * 查询演员字典
     *
     * @return {@link List }<{@link DictNode }>
     */
    List<DictNode> dicts(String name);

    /**
     *
     * 查询演员列表
     * @param name 姓名
     * @param current 当前页
     * @param size 每页数量
     * @return {@link IPage }<{@link VideoPerformer }>
     */
    IPage<VideoPerformer> performers(String name, Integer current, Integer size);

    /**
     *
     * 校验演员名称是否唯一
     * @param excludeId 排除的id
     * @param name  姓名
     * @return boolean
     */
    boolean nameValid(Long excludeId, String name);

}
