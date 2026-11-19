package com.jing.msc.cobweb.vo.sys;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 按编码取出的字典数据。列表型字典的字典项全部挂在根上，树形字典按父子关系嵌套。
 *
 * @author : jing
 * @since : 2026/11/4 15:51
 */
@Data
@Schema(name = "DictData", title = "字典数据", description = "按编码返回的字典数据")
public class DictData {

    @Schema(description = "字典Id")
    private Long id;

    @Schema(description = "字典编码")
    private String code;

    @Schema(description = "字典类型，0：系统类，1：业务类")
    private Integer type;

    @Schema(description = "数据结构，0：列表，1：树形")
    private Integer structure;

    @Schema(description = "字典描述")
    private String desc;

    @Schema(description = "字典项。列表型为扁平数据，树形为嵌套数据")
    private List<DictNode> items;

}
