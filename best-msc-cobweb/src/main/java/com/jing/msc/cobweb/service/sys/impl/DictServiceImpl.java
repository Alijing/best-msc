package com.jing.msc.cobweb.service.sys.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jing.common.core.enums.ResultEnum;
import com.jing.common.core.exception.CustomException;
import com.jing.msc.cobweb.entity.sys.Dict;
import com.jing.msc.cobweb.entity.sys.DictItem;
import com.jing.msc.cobweb.mapper.sys.DictMapper;
import com.jing.msc.cobweb.service.sys.DictItemService;
import com.jing.msc.cobweb.service.sys.DictService;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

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
        LambdaQueryWrapper<Dict> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dict::getCode, dict.getCode());
        Dict one = getOne(wrapper);
        if (Objects.nonNull(one)) {
            if (!Objects.equals(one.getId(), dict.getId())) {
                throw new CustomException(ResultEnum.PARAM_ERROR.getCode(), "字典编码已存在");
            }
        }
        boolean update = saveOrUpdate(dict);
        if (!update) {
            throw new CustomException(ResultEnum.SQL_EXCEPTION);
        }
        return dict.getId();
    }

    @Override
    public void logicDelete(List<Long> ids) {
        Assert.notEmpty(ids, "请选择需要删除的数据");
        List<Dict> dicts = listByIds(ids);
        dicts.forEach(dict -> {
            if (Objects.equals(dict.getType(), 0)) {
                throw new CustomException(ResultEnum.PARAM_ERROR.getCode(), "【" + dict.getCode() + "】该字典为系统类，不允许删除");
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
        wrapper.select(DictItem::getId, DictItem::getVal, DictItem::getName)
                .eq(DictItem::getDictId, dictId)
                .eq(DictItem::getLogicDel, 0)
                .orderByAsc(DictItem::getSort);
        List<DictItem> dictItems = itemService.list(wrapper);
        if (CollectionUtils.isNotEmpty(dictItems)) {
            return dictItems;
        }
        return Collections.emptyList();
    }


}
