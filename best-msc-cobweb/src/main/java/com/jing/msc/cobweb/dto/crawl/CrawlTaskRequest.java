package com.jing.msc.cobweb.dto.crawl;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author : jing 
 * @since : 2026/10/22 11:21
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "采集任务请求参数")
public class CrawlTaskRequest {

    @Schema(description = "目标网页 URL")
    private String url;

    @Schema(description = "容器选择器")
    private String containerSelector;

    @Schema(description = "项目选择器")
    private String itemSelector;

    @Schema(description = "下一页URL")
    private String nextUrl;

    @Schema(description = "最大页数")
    private Integer maxPages;

    @Schema(description = "延迟时间")
    private Float delay;

    @Schema(description = "并发数")
    private Integer concurrency;

    @Schema(description = "是否包含内容")
    private Boolean withContent;

    @Schema(description = "是否跟随分页")
    private Boolean followPagination;

    @Schema(description = "内容选择器")
    private String contentSelector;

    @Schema(description = "是否清理内容")
    private Boolean clean;

}
