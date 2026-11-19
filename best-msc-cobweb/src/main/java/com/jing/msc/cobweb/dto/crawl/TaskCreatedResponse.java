package com.jing.msc.cobweb.dto.crawl;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 任务创建响应
 */
@Schema(description = "任务创建响应参数")
public record TaskCreatedResponse(
        @Schema(description = "任务ID")
        String taskId,
        @Schema(description = "任务状态，pending / running / completed / failed")
        String status
) {
}
