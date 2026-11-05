package com.jing.msc.cobweb.service.sys.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jing.common.core.enums.ResultEnum;
import com.jing.common.core.exception.BizException;
import com.jing.msc.cobweb.entity.sys.Dict;
import com.jing.msc.cobweb.entity.sys.DictItem;
import com.jing.msc.cobweb.entity.sys.vo.DictData;
import com.jing.msc.cobweb.entity.sys.vo.DictNode;
import com.jing.msc.cobweb.mapper.sys.DictMapper;
import com.jing.msc.cobweb.service.sys.DictItemService;
import com.jing.msc.cobweb.service.sys.DictService;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author : jing
 * @since : 2024-08-21 10:48:22
 */
@Service(value = "dictService")
public class DictServiceImpl extends ServiceImpl<DictMapper, Dict> implements DictService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource(name = "dictItemService")
    private DictItemService itemService;

    @Override
    public long createOrUpdate(Dict dict) {
        normalizeStructure(dict);
        LambdaQueryWrapper<Dict> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dict::getCode, dict.getCode());
        Dict one = getOne(wrapper);
        if (Objects.nonNull(one) && !Objects.equals(one.getId(), dict.getId())) {
            throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "字典编码已存在");
        }
        if (dict.getId() != null) {
            Dict existed = Objects.nonNull(one) ? one : getById(dict.getId());
            if (existed == null) {
                throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "字典不存在");
            }
            Integer oldStructure = existed.getStructure() == null ? 0 : existed.getStructure();
            if (!Objects.equals(oldStructure, dict.getStructure())) {
                assertCanChangeStructure(dict.getId(), dict.getStructure());
            }
        }
        boolean update = saveOrUpdate(dict);
        if (!update) {
            throw new BizException(ResultEnum.SQL_EXCEPTION);
        }
        return dict.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logicDelete(List<Long> ids) {
        Assert.notEmpty(ids, "请选择需要删除的数据");
        List<Dict> dicts = listByIds(ids);
        dicts.forEach(dict -> {
            if (Objects.equals(dict.getType(), 0)) {
                throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "【" + dict.getCode() + "】该字典为系统类，不允许删除");
            }
        });
        itemService.logicDeleteByDictId(ids);
        UpdateWrapper<Dict> wrapper = new UpdateWrapper<>();
        wrapper.set("logic_del", 1);
        wrapper.in("id", ids);
        update(wrapper);
    }

    @Override
    public List<DictItem> getDictItemList(String dictCode) {
        Assert.hasText(dictCode, "字典编码不能为空");
        List<DictItem> dictItems = baseMapper.selectDictItemByCode(dictCode);
        if (CollectionUtils.isNotEmpty(dictItems)) {
            return dictItems;
        }
        return Collections.emptyList();
    }

    @Override
    public List<DictItem> getDictItemList(long dictId) {
        LambdaQueryWrapper<DictItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(DictItem::getId, DictItem::getParentId, DictItem::getVal, DictItem::getName, DictItem::getSort)
                .eq(DictItem::getDictId, dictId)
                .eq(DictItem::getLogicDel, 0)
                .orderByAsc(DictItem::getSort);
        List<DictItem> dictItems = itemService.list(wrapper);
        if (CollectionUtils.isNotEmpty(dictItems)) {
            return dictItems;
        }
        return Collections.emptyList();
    }

    @Override
    public List<DictItem> getDictItemTree(String dictCode) {
        Dict dict = findAlive(dictCode);
        return getDictItemTree(dict.getId());
    }

    @Override
    public List<DictItem> getDictItemTree(long dictId) {
        LambdaQueryWrapper<DictItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DictItem::getDictId, dictId)
                .orderByAsc(DictItem::getSort);
        return buildItemTree(itemService.list(wrapper));
    }

    @Override
    public DictData getDictData(String dictCode) {
        Dict dict = findAlive(dictCode);
        DictData data = new DictData();
        data.setId(dict.getId());
        data.setCode(dict.getCode());
        data.setType(dict.getType());
        data.setStructure(dict.getStructure() == null ? 0 : dict.getStructure());
        data.setDesc(dict.getDesc());
        data.setItems(toNodes(getDictItemTree(dict.getId())));
        return data;
    }

    private void normalizeStructure(Dict dict) {
        if (dict.getStructure() == null) {
            if (dict.getId() == null) {
                dict.setStructure(0);
            } else {
                Dict existed = getById(dict.getId());
                dict.setStructure(existed == null || existed.getStructure() == null ? 0 : existed.getStructure());
            }
        }
        if (!Objects.equals(dict.getStructure(), 0) && !Objects.equals(dict.getStructure(), 1)) {
            throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "字典数据结构只能是0或1");
        }
    }

    private void assertCanChangeStructure(Long dictId, Integer structure) {
        if (!Objects.equals(structure, 0)) {
            return;
        }
        LambdaQueryWrapper<DictItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DictItem::getDictId, dictId)
                .isNotNull(DictItem::getParentId)
                .ne(DictItem::getParentId, 0L);
        if (itemService.count(wrapper) > 0) {
            throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "存在非根节点字典项，不能改为列表");
        }
    }

    private Dict findAlive(String dictCode) {
        if (dictCode == null || dictCode.trim().isEmpty()) {
            throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "字典编码不能为空");
        }
        LambdaQueryWrapper<Dict> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dict::getCode, dictCode).eq(Dict::getLogicDel, 0);
        Dict dict = getOne(wrapper);
        if (dict == null) {
            throw new BizException(ResultEnum.PARAM_ERROR.getCode(), "字典不存在");
        }
        return dict;
    }

    private List<DictItem> buildItemTree(List<DictItem> items) {
        if (CollectionUtils.isEmpty(items)) {
            return Collections.emptyList();
        }
        Map<Long, DictItem> itemMap = new LinkedHashMap<>();
        for (DictItem item : items) {
            if (item.getParentId() == null) {
                item.setParentId(0L);
            }
            item.setChildren(null);
            itemMap.put(item.getId(), item);
        }
        List<DictItem> roots = new ArrayList<>();
        for (DictItem item : itemMap.values()) {
            Long parentId = item.getParentId();
            if (Objects.equals(parentId, 0L) || !itemMap.containsKey(parentId) || createsCycle(item, itemMap)) {
                roots.add(item);
                continue;
            }
            DictItem parent = itemMap.get(parentId);
            if (parent.getChildren() == null) {
                parent.setChildren(new ArrayList<>());
            }
            parent.getChildren().add(item);
        }
        return roots;
    }

    private boolean createsCycle(DictItem item, Map<Long, DictItem> itemMap) {
        Set<Long> visited = new HashSet<>();
        Long cursor = item.getParentId();
        while (cursor != null && !Objects.equals(cursor, 0L)) {
            if (Objects.equals(cursor, item.getId()) || !visited.add(cursor)) {
                return true;
            }
            DictItem parent = itemMap.get(cursor);
            if (parent == null) {
                return false;
            }
            cursor = parent.getParentId();
        }
        return false;
    }

    private List<DictNode> toNodes(List<DictItem> items) {
        if (CollectionUtils.isEmpty(items)) {
            return Collections.emptyList();
        }
        List<DictNode> nodes = new ArrayList<>();
        for (DictItem item : items) {
            DictNode node = new DictNode();
            node.setId(item.getId());
            node.setParentId(item.getParentId() == null ? 0L : item.getParentId());
            node.setVal(item.getVal());
            node.setName(item.getName());
            List<DictNode> children = toNodes(item.getChildren());
            node.setChildren(children.isEmpty() ? null : children);
            nodes.add(node);
        }
        return nodes;
    }


}
