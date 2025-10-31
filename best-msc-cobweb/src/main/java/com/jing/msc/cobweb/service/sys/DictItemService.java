package com.jing.msc.cobweb.service.sys;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jing.msc.cobweb.entity.sys.DictItem;

import java.util.List;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author : jing
 * @since : 2024-08-21 10:48:22
 */
public interface DictItemService extends IService<DictItem> {

    /**
     * 新增或更新字典项
     *
     * @param item 字典项
     * @return long
     */
    long createOrUpdate(DictItem item);

    /**
     * 逻辑删除字典项
     *
     * @param longs 字典项Id
     */
    void logicDelete(List<Long> longs);

    /**
     * 通过字典Id 逻辑删除字典项
     *
     * @param dictIds 字典Id
     */
    void logicDeleteByDictId(List<Long> dictIds);

}
