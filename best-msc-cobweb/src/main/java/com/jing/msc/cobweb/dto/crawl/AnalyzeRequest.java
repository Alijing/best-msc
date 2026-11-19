package com.jing.msc.cobweb.dto.crawl;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 网页结构分析请求
 */
@Schema(description = "网页结构分析请求")
public record AnalyzeRequest(
        @Schema(description = "目录页 URL")
        String url,
        @Schema(description = "是否使用 playwright")
        Boolean usePlaywright
) {
}
