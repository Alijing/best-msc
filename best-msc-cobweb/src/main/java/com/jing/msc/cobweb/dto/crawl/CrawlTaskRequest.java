package com.jing.msc.cobweb.dto.crawl;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 采集任务请求参数
 */
@Schema(description = "采集任务请求参数")
public record CrawlTaskRequest(
        @Schema(description = "目标网页 URL")
        String url,
        @Schema(description = "容器选择器")
        String containerSelector,
        @Schema(description = "项目选择器")
        String itemSelector,
        @Schema(description = "下一页URL")
        String nextUrl,
        @Schema(description = "最大页数")
        Integer maxPages,
        @Schema(description = "延迟时间")
        Float delay,
        @Schema(description = "并发数")
        Integer concurrency,
        @Schema(description = "是否包含内容")
        Boolean withContent,
        @Schema(description = "是否跟随分页")
        Boolean followPagination,
        @Schema(description = "内容选择器")
        String contentSelector,
        @Schema(description = "是否清理内容")
        Boolean clean
) {
}
