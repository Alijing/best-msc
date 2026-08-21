package com.jing.msc.cobweb.entity.crawl.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author : jing
 * @since : 2025/12/3 16:59
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "数据提取")
public class WebDataExtraction {

    @Schema(description = "字段名")
    private String field;

    @Schema(description = "判断数据唯一的标记")
    private Boolean unique;

    @Schema(description = "方法")
    private String method;

    @Schema(description = "选择器")
    private String selector;

    @Schema(description = "属性")
    private String attribute;

}
