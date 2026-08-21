package com.jing.msc.cobweb.entity.crawl.dto;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author : jing
 * @since : 2025/12/10 15:42
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "网络数据采集配置")
public class WebDataCollectConf {

    @Schema(description = "目标链接，既可以是具体的地址，也可以是 WebDataExtraction 中某个字段（取该字段提取的地址）")
    private String url;

    @JSONField(name = "data_field")
    @Schema(description = "返回数据字段")
    private String dataField;

    @JSONField(name = "next_page_selector")
    @Schema(description = "下一页链接选择器")
    private String nextPageSelector;

    @Schema(description = "操作")
    private List<WebDataAction> actions;

    @JSONField(name = "data_extraction")
    @Schema(description = "数据提取")
    private List<WebDataExtraction> dataExtraction;

    @JSONField(name = "lower_level_page_config")
    @Schema(description = "下级页面配置")
    private List<WebDataCollectConf> lowerLevelPageConfig;

}
