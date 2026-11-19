package com.jing.msc.cobweb.vo.sys;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author : jing 
 * @since : 2026/4/3 13:52
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "DictNode", title = "字典节点", description = "字典节点")
public class DictNode {

    @Schema(description = "字典项Id")
    private Long id;

    @Schema(description = "字典项父级Id，根节点为0")
    private Long parentId;

    @Schema(description = "字典项值")
    private String val;

    @Schema(description = "字典项名称")
    private String name;

    @Schema(description = "字典项子节点，叶子节点为空")
    private List<DictNode> children;

}
