package com.jing.msc.cobweb.dto.crawl;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 同步抓一章正文请求
 */
@Schema(description = "同步抓一章正文")
public record ContentRequest(
        @Schema(description = "章节页 URL，仅允许 http 或 https", example = "https://example.com/1.html")
        String url,
        @Schema(description = "正文容器的 CSS 选择器。传入后必须能匹配，匹配不到时 data.error 会说明原因。为空则自动识别", example = "#content")
        String contentSelector,
        @Schema(description = "是否跟随正文里的「下一页」继续抓取", example = "true")
        Boolean followPagination,
        @Schema(description = "这一章最多跟随的分页数，范围 1–100", example = "20")
        Integer maxPages,
        @Schema(description = "是否使用浏览器渲染。当前不支持，传 true 时返回 400", example = "false")
        Boolean usePlaywright,
        @Schema(description = "是否去掉常见广告、水印和站点提示", example = "true")
        Boolean clean
) {
}
