package com.jing.msc.cobweb.service.sys.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jing.common.core.enums.ResultEnum;
import com.jing.common.core.exception.BizException;
import com.jing.msc.cobweb.entity.sys.Dict;
import com.jing.msc.cobweb.entity.sys.DictItem;
import com.jing.msc.cobweb.mapper.sys.DictItemMapper;
import com.jing.msc.cobweb.mapper.sys.DictMapper;
import com.jing.msc.cobweb.service.sys.DictItemService;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author : jing
 * @since : 2024-08-21 10:48:22
 */
@Service(value = "dictItemService")
public class DictItemServiceImpl extends ServiceImpl<DictItemMapper, DictItem> implements DictItemService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private DictMapper dictMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public long createOrUpdate(DictItem item) {
        if (Objects.nonNull(item.getId())) {
            DictItem existed = getById(item.getId());
            if (existed == null) {
                throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "字典项不存在");
            }
            Assert.isTrue(!Objects.equals(existed.getAllowMdf(), 0), "该字典项不允许修改");
            if (item.getDictId() == null) {
                item.setDictId(existed.getDictId());
            } else if (!Objects.equals(existed.getDictId(), item.getDictId())) {
                throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "不能变更所属字典");
            }
            if (item.getParentId() == null) {
                item.setParentId(existed.getParentId() == null ? 0L : existed.getParentId());
            }
        } else if (item.getParentId() == null) {
            item.setParentId(0L);
        }
        Assert.notNull(item.getDictId(), "字典Id不能为空");
        Dict dict = dictMapper.selectById(item.getDictId());
        if (dict == null || Objects.equals(dict.getLogicDel(), 1)) {
            throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "字典不存在");
        }
        assertParent(item, dict.getStructure() == null ? 0 : dict.getStructure());
        LambdaQueryWrapper<DictItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DictItem::getDictId, item.getDictId());
        wrapper.eq(DictItem::getVal, item.getVal());
        DictItem one = getOne(wrapper);
        if (Objects.nonNull(one) && !Objects.equals(one.getId(), item.getId())) {
            throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "该字典项已存在");
        }
        boolean update = saveOrUpdate(item);
        if (!update) {
            throw new BizException(ResultEnum.SQL_EXCEPTION);
        }
        return item.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logicDelete(List<Long> longs) {
        Assert.notEmpty(longs, "请选择需要删除的数据");
        List<DictItem> selected = listByIds(longs);
        Assert.notEmpty(selected, "请选择需要删除的数据");
        Set<Long> dictIds = selected.stream().map(DictItem::getDictId).collect(Collectors.toSet());
        LambdaQueryWrapper<DictItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(DictItem::getDictId, dictIds);
        List<DictItem> allItems = list(wrapper);
        Map<Long, List<DictItem>> childrenMap = new HashMap<>();
        for (DictItem item : allItems) {
            Long parentId = item.getParentId() == null ? 0L : item.getParentId();
            childrenMap.computeIfAbsent(parentId, key -> new ArrayList<>()).add(item);
        }
        Map<Long, DictItem> toDelete = new LinkedHashMap<>();
        for (DictItem item : selected) {
            collectDescendants(item, childrenMap, toDelete);
        }
        logicDelete(new ArrayList<>(toDelete.values()), new ArrayList<>(toDelete.keySet()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logicDeleteByDictId(List<Long> dictIds) {
        Assert.notEmpty(dictIds, "请选择需要删除的数据");
        LambdaQueryWrapper<DictItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(DictItem::getDictId, dictIds);
        List<DictItem> dictItems = list(wrapper);
        if (CollectionUtils.isEmpty(dictItems)) {
            return;
        }
        List<Long> collect = dictItems.stream().map(DictItem::getId).collect(Collectors.toList());
        logicDelete(dictItems, collect);
    }

    private void assertParent(DictItem item, Integer structure) {
        if (Objects.equals(structure, 0)) {
            if (!Objects.equals(item.getParentId(), 0L)) {
                throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "列表型字典不能设置上级字典项");
            }
            return;
        }
        if (Objects.equals(item.getParentId(), 0L)) {
            return;
        }
        if (Objects.equals(item.getParentId(), item.getId())) {
            throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "上级字典项不能是自身");
        }
        DictItem parent = getById(item.getParentId());
        if (parent == null || !Objects.equals(parent.getDictId(), item.getDictId())) {
            throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "上级字典项不存在");
        }
        Long cursor = parent.getParentId();
        Set<Long> visited = new HashSet<>();
        while (cursor != null && !Objects.equals(cursor, 0L)) {
            if (Objects.equals(cursor, item.getId()) || !visited.add(cursor)) {
                throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "上级字典项不能是当前项的下级");
            }
            DictItem ancestor = getById(cursor);
            if (ancestor == null) {
                break;
            }
            cursor = ancestor.getParentId();
        }
    }

    private void collectDescendants(DictItem item, Map<Long, List<DictItem>> childrenMap, Map<Long, DictItem> acc) {
        if (item == null || acc.containsKey(item.getId())) {
            return;
        }
        acc.put(item.getId(), item);
        List<DictItem> children = childrenMap.get(item.getId());
        if (CollectionUtils.isEmpty(children)) {
            return;
        }
        for (DictItem child : children) {
            collectDescendants(child, childrenMap, acc);
        }
    }

    private void logicDelete(List<DictItem> dictItems, List<Long> longs) {
        Assert.notEmpty(dictItems, "请选择需要删除的数据");
        dictItems.forEach(item -> {
            if (Objects.equals(item.getAllowDel(), 0)) {
                throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "【" + item.getName() + "】该字典项不允许删除");
            }
        });
        UpdateWrapper<DictItem> wrapper = new UpdateWrapper<>();
        wrapper.set("logic_del", 1);
        wrapper.in("id", longs);
        update(wrapper);
    }

}
