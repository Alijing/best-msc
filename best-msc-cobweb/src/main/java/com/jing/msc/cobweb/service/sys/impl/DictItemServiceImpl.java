package com.jing.msc.cobweb.service.sys.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jing.common.core.enums.ResultEnum;
import com.jing.common.core.exception.CustomException;
import com.jing.msc.cobweb.entity.sys.DictItem;
import com.jing.msc.cobweb.mapper.sys.DictItemMapper;
import com.jing.msc.cobweb.service.sys.DictItemService;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.List;
import java.util.Objects;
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

    @Override
    public long createOrUpdate(DictItem item) {
        if (Objects.nonNull(item.getId())) {
            DictItem target = getById(item.getId());
            Assert.isTrue(0 != target.getAllowMdf(), "该字典项不允许修改");
        }
        LambdaQueryWrapper<DictItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DictItem::getDictId, item.getDictId());
        wrapper.eq(DictItem::getVal, item.getVal());
        DictItem one = getOne(wrapper);
        if (Objects.nonNull(one)) {
            if (!Objects.equals(one.getId(), item.getId())) {
                throw new CustomException(ResultEnum.PARAM_ERROR.getCode(), "该字典项已存在");
            }
        }
        boolean update = saveOrUpdate(item);
        if (!update) {
            throw new CustomException(ResultEnum.SQL_EXCEPTION);
        }
        return item.getId();
    }

    @Override
    public void logicDelete(List<Long> longs) {
        Assert.notEmpty(longs, "请选择需要删除的数据");
        List<DictItem> dictItems = listByIds(longs);
        logicDelete(dictItems, longs);
    }

    @Override
    public void logicDeleteByDictId(List<Long> dictIds) {
        Assert.notEmpty(dictIds, "请选择需要删除的数据");
        LambdaQueryWrapper<DictItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DictItem::getDictId, dictIds);
        List<DictItem> dictItems = list(wrapper);
        if (CollectionUtils.isEmpty(dictItems)) {
            return;
        }
        List<Long> collect = dictItems.stream().map(DictItem::getId).collect(Collectors.toList());
        logicDelete(dictItems, collect);
    }

    private void logicDelete(List<DictItem> dictItems, List<Long> longs) {
        Assert.notEmpty(dictItems, "请选择需要删除的数据");
        dictItems.forEach(item -> {
            if (Objects.equals(item.getAllowDel(), 0)) {
                throw new CustomException(ResultEnum.PARAM_ERROR.getCode(), "【" + item.getName() + "该字典项不允许删除");
            }
        });
        UpdateWrapper<DictItem> wrapper = new UpdateWrapper<>();
        wrapper.set("logic_del", 1);
        wrapper.in("id", longs);
        update(wrapper);
    }

}
