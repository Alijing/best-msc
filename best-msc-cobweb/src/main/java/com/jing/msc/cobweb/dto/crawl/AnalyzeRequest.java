package com.jing.msc.cobweb.dto.crawl;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author : jing 
 * @since : 2026/10/22 10:48
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "网页结构分析请求")
public class AnalyzeRequest {

    @Schema(description = "目录页 URL")
    private String url;

    @Schema(description = "是否使用 playwright")
    private Boolean usePlaywright;

}
