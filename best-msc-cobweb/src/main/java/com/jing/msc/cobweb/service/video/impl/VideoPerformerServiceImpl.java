package com.jing.msc.cobweb.service.video.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jing.msc.cobweb.entity.sys.vo.DictNode;
import com.jing.msc.cobweb.entity.video.VideoPerformer;
import com.jing.msc.cobweb.mapper.video.VideoPerformerMapper;
import com.jing.msc.cobweb.service.video.VideoPerformerService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author : jing 
 * @since : 2026/4/3 14:28
 */
@Service(value = "videoPerformerService")
public class VideoPerformerServiceImpl extends ServiceImpl<VideoPerformerMapper, VideoPerformer> implements VideoPerformerService {

    @Override
    public List<DictNode> dicts(String name) {
        QueryWrapper<VideoPerformer> query = new QueryWrapper<>();
        if (StringUtils.isNotBlank(name)) {
            query.like("name", name);
        }
        List<VideoPerformer> list = list(query);
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        return list.stream().map(item -> {
            DictNode node = new DictNode();
            node.setId(item.getId());
            node.setName(item.getName());
            return node;
        }).collect(Collectors.toList());
    }

    @Override
    public IPage<VideoPerformer> performers(String name, Integer current, Integer size) {
        QueryWrapper<VideoPerformer> query = new QueryWrapper<>();
        if (StringUtils.isNotBlank(name)) {
            query.like("name", name);
        }
        IPage<VideoPerformer> page = new Page<>(current, size);
        return page(page, query);
    }

    @Override
    public boolean nameValid(Long excludeId, String name) {
        Assert.notNull(name, "演员姓名不能为空");
        QueryWrapper<VideoPerformer> query = new QueryWrapper<>();
        query.eq("name", name);
        List<VideoPerformer> list = list(query);
        if (CollectionUtils.isEmpty(list)) {
            return true;
        }
        return list.size() == 1 && list.get(0).getId().equals(excludeId);
    }

}
