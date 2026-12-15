package com.jing.msc.cobweb.vo.sys;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 操作日志统计概览
 *
 * @author jing
 * @since 2026-03-11
 */
@Data
@Schema(name = "OperLogStats", title = "操作日志统计")
public class OperLogStats implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "总记录数")
    private Long total = 0L;

    @Schema(description = "成功数")
    private Long successCount = 0L;

    @Schema(description = "失败数")
    private Long failCount = 0L;

    @Schema(description = "平均耗时（毫秒）")
    private Long avgCostTime = 0L;

    @Schema(description = "近 24 小时失败数")
    private Long recentFailCount = 0L;

    @Schema(description = "高危操作数（新增/修改/删除/导出）")
    private Long riskCount = 0L;

    @Schema(description = "业务类型分布")
    private List<NameCount> businessTypeStats = new ArrayList<>();

    @Schema(description = "模块 Top")
    private List<NameCount> moduleStats = new ArrayList<>();

    /**
     * 名称-数量统计项
     */
    @Data
    @Schema(name = "OperLogNameCount", title = "名称数量统计")
    public static class NameCount implements Serializable {

        private static final long serialVersionUID = 1L;

        @Schema(description = "名称")
        private String name;

        @Schema(description = "数量")
        private Long count;

        public NameCount() {
        }

        public NameCount(String name, Long count) {
            this.name = name;
            this.count = count;
        }
    }

}
