package com.jing.msc.cobweb.dto.crawl;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author : jing 
 * @since : 2026/10/23 17:04
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "用调用方给出的选择器，从一页里抽出链接")
public class ExtractRequest {

    @Schema(description = "要提取链接的页面 URL，仅允许 http 或 https", example = "https://example.com/book/1/")
    private String url;

    @Schema(description = "链接所在容器的 CSS 选择器", example = "#list")
    private String containerSelector;

    @Schema(description = "容器内链接元素的 CSS 选择器", example = "a")
    private String itemSelector;

    @Schema(description = "是否使用浏览器渲染。当前不支持，传 true 时返回 400", example = "false")
    private Boolean usePlaywright;

}
