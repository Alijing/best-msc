package com.jing.msc.cobweb.dto.crawl;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 任务删除结果
 */
@Schema(description = "任务删除")
public record TaskDeleted(
        @Schema(description = "是否删除成功")
        Boolean ok
) {
}
