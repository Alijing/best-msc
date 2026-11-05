package com.jing.msc.cobweb.dto.crawl;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author : jing 
 * @since : 2026/10/22 14:03
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "小说章节详情")
public class ChapterItem {

    @Schema(description = "章节顺序")
    private Integer order;

    @Schema(description = "章节标题")
    private String title;

    @Schema(description = "章节URL")
    private String url;

    @Schema(description = "章节内容")
    private String content;

    @Schema(description = "章节内容页数")
    private Integer contentPages;

    @Schema(description = "章节内容错误信息")
    private String contentError;

}
