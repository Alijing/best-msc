package com.jing.msc.cobweb.dto.crawl;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author : jing 
 * @since : 2026/10/22 10:57
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "网页结构分析响应")
public class AnalyzeResponse {

    @Schema(description = "URL")
    private String url;

    @Schema(description = "容器选择器")
    private String containerSelector;

    @Schema(description = "项目选择器")
    private String itemSelector;

    @Schema(description = "下一页URL")
    private String nextUrl;

    @Schema(description = "下一页文本")
    private String nextText;

    @Schema(description = "置信度")
    private Float confidence;

    @Schema(description = "样本章节")
    private List<ChapterItem> sampleChapters;

}
