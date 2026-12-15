package com.jing.msc.cobweb.service.sys;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.jing.msc.cobweb.entity.sys.SysOperLog;
import com.jing.msc.cobweb.vo.sys.OperLogQueryParam;
import com.jing.msc.cobweb.vo.sys.OperLogStats;

import java.util.List;

/**
 * 操作日志服务
 *
 * @author jing
 * @since 2026-03-11
 */
public interface OperLogService extends IService<SysOperLog> {

    /**
     * 分页查询操作日志（列表不含大字段）
     */
    IPage<SysOperLog> pageList(OperLogQueryParam query);

    /**
     * 查询详情（含请求/响应全文）
     */
    SysOperLog detail(Long id);

    /**
     * 统计概览
     */
    OperLogStats stats();

    /**
     * 批量删除
     */
    boolean delete(List<Long> ids);

}
