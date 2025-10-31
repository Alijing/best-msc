package com.jing.msc.cobweb.entity.crawl;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.jing.common.core.serialize.IEnumDeserializer;
import com.jing.msc.cobweb.entity.crawl.dto.CrawlField;
import com.jing.msc.cobweb.enums.crawl.DataType;
import com.jing.msc.cobweb.enums.crawl.Mode;
import com.jing.msc.cobweb.enums.crawl.RetType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 爬取配置
 * </p>
 *
 * @author jing
 * @since 2024-12-18 11:35:10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "crawl_config", autoResultMap = true)
@Schema(description = "爬取配置")
public class CrawlConfig implements Serializable {

    private static final long serialVersionUID = 8526457095301686188L;

    @Schema(description = "自增主键")
    @TableId(value = "`id`", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "小说Id")
    @TableField("`novel_id`")
    private Long novelId;

    @JSONField(deserializeUsing = IEnumDeserializer.class)
    @Schema(description = "数据类型，0：小说目录，1：小说文本")
    @TableField("`type`")
    private DataType type;

    @JSONField(deserializeUsing = IEnumDeserializer.class)
    @Schema(description = "返回类型（0：列表，1：文本）")
    @TableField("`ret_type`")
    private RetType retType;

    @JSONField(deserializeUsing = IEnumDeserializer.class)
    @Schema(description = "爬取模式（0：网页爬取，1：API爬取）")
    @TableField("`mode`")
    private Mode mode;

    @Schema(description = "匹配规则")
    @TableField("`regex`")
    private String regex;

    @Schema(description = "策略名称")
    @TableField("`name`")
    private String name;

    @Schema(description = "基础CSS选择器")
    @TableField("`base_selector`")
    private String baseSelector;

    @Schema(description = "字段列表，当 ret_type = 0 时该字段有意义，返回的列表项字段信息")
    @TableField(value = "`fields`", typeHandler = JacksonTypeHandler.class)
    private List<CrawlField> fields;

    @Schema(description = "创建者用户Id")
    @TableField(value = "`gmt_creator`", fill = FieldFill.INSERT)
    private Long gmtCreator;

    @Schema(description = "创建时间")
    @TableField(value = "`gmt_create`", fill = FieldFill.INSERT)
    private LocalDateTime gmtCreate;

    @Schema(description = "更新时间")
    @TableField(value = "`gmt_modified`", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime gmtModified;

}
