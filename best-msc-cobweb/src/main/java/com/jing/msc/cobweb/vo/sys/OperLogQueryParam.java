package com.jing.msc.cobweb.vo.sys;

import com.jing.common.core.base.PagingRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 操作日志查询参数
 *
 * @author jing
 * @since 2026-03-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "OperLogQueryParam", title = "操作日志查询参数")
public class OperLogQueryParam extends PagingRequest {

    @Schema(description = "模块名称")
    private String module;

    @Schema(description = "操作标题（模糊）")
    private String title;

    @Schema(description = "业务类型")
    private Integer businessType;

    @Schema(description = "操作人账号（模糊）")
    private String operName;

    @Schema(description = "操作状态：0成功 1失败")
    private Integer status;

    @Schema(description = "操作 IP（模糊）")
    private String operIp;

    @Schema(description = "开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime beginTime;

    @Schema(description = "结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

}
