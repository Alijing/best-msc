package com.jing.msc.cobweb.entity.crawl.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author : jing
 * @since : 2025/12/3 16:52
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "数据采集动作")
public class WebDataAction {
    @Schema(description = "动作类型")
    private String type;

    @Schema(description = "选择器")
    private String selector;

    @Schema(description = "执行操作需要的值")
    private String value;

}
