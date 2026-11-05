package com.jing.msc.cobweb.dto.crawl;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author : jing 
 * @since : 2026/10/23 15:31
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "异步抓目录")
public class CrawlRequest {

    @Schema(description = "目录页 URL，仅允许 http 或 https", example = "https://example.com/book/1/")
    private String url;

    @Schema(description = "章节列表容器的 CSS 选择器。为空则自动识别，并在后续目录页复用", example = "#list")
    private String containerSelector;

    @Schema(description = "容器内章节链接的 CSS 选择器。为空则使用 a", example = "a")
    private String itemSelector;

    @Schema(description = "第一页的下一页绝对 URL。只用于第一页，后续页面自行识别", example = "https://example.com/book/1/2.html")
    private String nextUrl;

    @Schema(description = "目录最多翻页数，范围 1–5000。默认值为配置项 MAX_PAGES_DEFAULT", example = "20", minimum = "1", maximum = "5000")
    private Integer maxPages;

    @Schema(description = "目录页之间的最小间隔（秒），范围 0–10。比域名限速更严时才补足差额。默认值为配置项 DELAY_DEFAULT", example = "0", minimum = "0", maximum = "10")
    private Float delay;

    @Schema(description = "是否使用浏览器渲染。当前不支持，传 true 时返回 400", example = "false")
    private Boolean usePlaywright;

}
