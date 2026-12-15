package com.jing.msc.cobweb.service.sys.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.jing.msc.cobweb.entity.sys.SysOperLog;
import com.jing.msc.cobweb.mapper.sys.SysOperLogMapper;
import com.jing.msc.cobweb.service.sys.OperLogService;
import com.jing.msc.cobweb.vo.sys.OperLogQueryParam;
import com.jing.msc.cobweb.vo.sys.OperLogStats;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 操作日志服务实现
 *
 * @author jing
 * @since 2026-03-11
 */
@Service("operLogService")
public class OperLogServiceImpl extends ServiceImpl<SysOperLogMapper, SysOperLog> implements OperLogService {

    /** 列表默认排除的大字段 */
    private static final String[] LIST_EXCLUDE = {"request_param", "json_result"};

    @Override
    public IPage<SysOperLog> pageList(OperLogQueryParam query) {
        if (query == null) {
            query = new OperLogQueryParam();
        }
        int pageIndex = query.getPageIndex() == null || query.getPageIndex() < 1 ? 1 : query.getPageIndex();
        int pageSize = query.getPageSize() == null || query.getPageSize() < 1 ? 10 : query.getPageSize();
        Page<SysOperLog> page = new Page<>(pageIndex, pageSize);

        LambdaQueryWrapper<SysOperLog> wrapper = buildWrapper(query);
        wrapper.select(SysOperLog.class, info -> {
            String column = info.getColumn();
            for (String exclude : LIST_EXCLUDE) {
                if (exclude.equalsIgnoreCase(column)) {
                    return false;
                }
            }
            return true;
        });
        wrapper.orderByDesc(SysOperLog::getOperTime);
        return page(page, wrapper);
    }

    @Override
    public SysOperLog detail(Long id) {
        Assert.notNull(id, "日志 Id 不能为空");
        SysOperLog log = getById(id);
        Assert.notNull(log, "操作日志不存在");
        return log;
    }

    @Override
    public OperLogStats stats() {
        OperLogStats result = new OperLogStats();
        result.setTotal(count());
        result.setSuccessCount(count(new LambdaQueryWrapper<SysOperLog>().eq(SysOperLog::getStatus, 0)));
        result.setFailCount(count(new LambdaQueryWrapper<SysOperLog>().eq(SysOperLog::getStatus, 1)));
        result.setRecentFailCount(baseMapper.countFailSince(LocalDateTime.now().minusHours(24)));
        result.setRiskCount(baseMapper.countRiskOps());
        Long avgCost = baseMapper.avgCostTime();
        result.setAvgCostTime(avgCost == null ? 0L : avgCost);

        result.setBusinessTypeStats(baseMapper.groupByBusinessType());
        result.setModuleStats(baseMapper.groupByModule(10));
        return result;
    }

    @Override
    public boolean delete(List<Long> ids) {
        Assert.isTrue(CollectionUtils.isNotEmpty(ids), "请选择要删除的日志");
        return removeByIds(ids);
    }

    /**
     * 组装查询条件
     */
    private LambdaQueryWrapper<SysOperLog> buildWrapper(OperLogQueryParam query) {
        LambdaQueryWrapper<SysOperLog> wrapper = new LambdaQueryWrapper<>();
        if (query == null) {
            return wrapper;
        }
        wrapper.eq(StringUtils.isNotBlank(query.getModule()), SysOperLog::getModule, query.getModule())
                .like(StringUtils.isNotBlank(query.getTitle()), SysOperLog::getTitle, query.getTitle())
                .eq(query.getBusinessType() != null, SysOperLog::getBusinessType, query.getBusinessType())
                .like(StringUtils.isNotBlank(query.getOperName()), SysOperLog::getOperName, query.getOperName())
                .eq(query.getStatus() != null, SysOperLog::getStatus, query.getStatus())
                .like(StringUtils.isNotBlank(query.getOperIp()), SysOperLog::getOperIp, query.getOperIp())
                .ge(query.getBeginTime() != null, SysOperLog::getOperTime, query.getBeginTime())
                .le(query.getEndTime() != null, SysOperLog::getOperTime, query.getEndTime());
        return wrapper;
    }

}
