package com.jing.msc.cobweb.dto.crawl;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * 同步抓一章正文响应
 */
@Schema(description = "同步抓一章正文")
public record ContentResponse(
        @Schema(description = "请求里的章节 URL", example = "https://example.com/1.html")
        String url,
        @Schema(description = "跟随跳转后的最终 URL", example = "https://example.com/1.html")
        String finalUrl,
        @Schema(description = "章节标题。页面没有标题时为 null", example = "第一章")
        String title,
        @Schema(description = "合并后的正文。未抓到时为空字符串", example = "正文")
        String content,
        @Schema(description = "正文字符数", example = "2")
        int length,
        @Schema(description = "这一章实际抓取的分页数", example = "1")
        int pagesCrawled,
        @Schema(description = "各分页的最终 URL，按抓取顺序")
        List<String> pageUrls,
        @Schema(description = "选择器未命中或未识别到正文时的说明。成功时为 null")
        String error
) {
}
