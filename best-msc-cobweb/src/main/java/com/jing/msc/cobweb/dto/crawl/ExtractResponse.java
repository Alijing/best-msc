package com.jing.msc.cobweb.dto.crawl;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author : jing 
 * @since : 2026/10/23 17:04
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "用调用方给出的选择器，从一页里抽出链接")
public class ExtractResponse {

    @Schema(description = "抓取并跟随跳转后的最终 URL", example = "https://example.com/book/1/")
    private String url;

    @Schema(description = "抽出的章节数。选择器未命中时为 0", example = "1")
    private Integer count;

    @Schema(description = "抽出的章节，已按顺序编号", example = "[{\"order\": 1, \"title\": \"第一章\", \"url\": \"https://example.com/1.html\"}]")
    private List<ChapterItem> chapters;

    @Schema(description = "容器选择器未匹配时的说明。命中时为 null。此时接口 code 仍为 200", example = "containerSelector 未匹配到元素: #list")
    private String error;

}
