package com.jing.msc.cobweb.dto.crawl;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 异步抓目录请求
 */
@Schema(description = "异步抓目录")
public record CrawlRequest(
        @Schema(description = "目录页 URL，仅允许 http 或 https", example = "https://example.com/book/1/")
        String url,
        @Schema(description = "章节列表容器的 CSS 选择器。为空则自动识别，并在后续目录页复用", example = "#list")
        String containerSelector,
        @Schema(description = "容器内章节链接的 CSS 选择器。为空则使用 a", example = "a")
        String itemSelector,
        @Schema(description = "第一页的下一页绝对 URL。只用于第一页，后续页面自行识别")
        String nextUrl,
        @Schema(description = "目录最多翻页数，范围 1–5000", example = "20")
        Integer maxPages,
        @Schema(description = "目录页之间的最小间隔（秒）", example = "0")
        Float delay,
        @Schema(description = "是否使用浏览器渲染。当前不支持，传 true 时返回 400", example = "false")
        Boolean usePlaywright
) {
}
