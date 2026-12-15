package com.jing.msc.cobweb.mapper.sys;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jing.msc.cobweb.entity.sys.SysOperLog;
import com.jing.msc.cobweb.vo.sys.OperLogStats;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 操作日志 Mapper
 *
 * @author jing
 * @since 2026-03-11
 */
public interface SysOperLogMapper extends BaseMapper<SysOperLog> {

    /**
     * 近一段时间失败数
     */
    @Select("SELECT COUNT(1) FROM sys_oper_log WHERE status = 1 AND oper_time >= #{since}")
    Long countFailSince(@Param("since") LocalDateTime since);

    /**
     * 高危操作数（新增/修改/删除/导出）
     */
    @Select("SELECT COUNT(1) FROM sys_oper_log WHERE business_type IN (1, 2, 3, 5)")
    Long countRiskOps();

    /**
     * 平均耗时（毫秒）
     */
    @Select("SELECT CAST(IFNULL(AVG(cost_time), 0) AS SIGNED) FROM sys_oper_log WHERE cost_time IS NOT NULL")
    Long avgCostTime();

    /**
     * 按业务类型统计
     */
    @Select("""
            SELECT CAST(business_type AS CHAR) AS name, COUNT(1) AS count
            FROM sys_oper_log
            GROUP BY business_type
            ORDER BY count DESC
            """)
    List<OperLogStats.NameCount> groupByBusinessType();

    /**
     * 按模块统计 Top
     */
    @Select("""
            SELECT module AS name, COUNT(1) AS count
            FROM sys_oper_log
            WHERE module IS NOT NULL AND module <> ''
            GROUP BY module
            ORDER BY count DESC
            LIMIT #{limit}
            """)
    List<OperLogStats.NameCount> groupByModule(@Param("limit") int limit);

}
