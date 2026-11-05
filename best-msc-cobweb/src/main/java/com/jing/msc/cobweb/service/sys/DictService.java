package com.jing.msc.cobweb.service.sys;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jing.msc.cobweb.entity.sys.Dict;
import com.jing.msc.cobweb.entity.sys.DictItem;
import com.jing.msc.cobweb.entity.sys.vo.DictData;

import java.util.List;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author : jing
 * @since : 2024-08-21 10:48:22
 */
public interface DictService extends IService<Dict> {


    /**
     * 创建或更新字典
     *
     * @param dict 字典数据
     * @return long 字典Id
     */
    long createOrUpdate(Dict dict);

    /**
     * 逻辑删除字典
     *
     * @param ids 字典Id列表
     */
    void logicDelete(List<Long> ids);

    /**
     * 通过字典编码获取字典项列表
     *
     * @param dictCode 字典编码
     * @return {@link List }<{@link DictItem }>
     */
    List<DictItem> getDictItemList(String dictCode);

    /**
     * 通过字典Id获取字典项列表
     *
     * @param dictId 字典Id
     * @return {@link List }<{@link DictItem }>
     */
    List<DictItem> getDictItemList(long dictId);

    /**
     * 通过字典编码获取字典项树。列表型字典的字典项全部作为根节点返回。
     *
     * @param dictCode 字典编码
     * @return {@link List }<{@link DictItem }>
     */
    List<DictItem> getDictItemTree(String dictCode);

    /**
     * 通过字典Id获取字典项树。列表型字典的字典项全部作为根节点返回。
     *
     * @param dictId 字典Id
     * @return {@link List }<{@link DictItem }>
     */
    List<DictItem> getDictItemTree(long dictId);

    /**
     * 通过字典编码获取字典数据。列表型返回扁平字典项，树形返回嵌套字典项。
     *
     * @param dictCode 字典编码
     * @return {@link DictData }
     */
    DictData getDictData(String dictCode);


}
