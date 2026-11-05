package com.jing.msc.cobweb.dto.crawl;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author : jing 
 * @since : 2026/10/23 16:56
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "同步抓一章正文")
public class ContentResponse {

    @Schema(description = "请求里的章节 URL", example = "https://example.com/1.html")
    private String url;

    @Schema(description = "跟随跳转后的最终 URL", example = "https://example.com/1.html")
    private String finalUrl;

    @Schema(description = "章节标题。页面没有标题时为 null", example = "第一章")
    private String title;

    @Schema(description = "合并后的正文。未抓到时为空字符串", example = "正文")
    private String content;

    @Schema(description = "正文字符数", example = "2")
    private int length;

    @Schema(description = "这一章实际抓取的分页数", example = "1")
    private int pagesCrawled;

    @Schema(description = "各分页的最终 URL，按抓取顺序", example = "https://example.com/1.html")
    private List<String> pageUrls;

    @Schema(description = "选择器未命中或未识别到正文时的说明。成功时为 null。此时接口 code 仍为 200，已抓到的前文仍在 content", example = "contentSelector 未匹配: #content")
    private String error;

}
