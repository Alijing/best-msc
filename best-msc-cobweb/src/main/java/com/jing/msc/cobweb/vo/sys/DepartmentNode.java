package com.jing.msc.cobweb.vo.sys;

import com.alibaba.fastjson2.annotation.JSONField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author : jing
 * @projectName : best-msc
 * @packageName : com.jing.msc.cobweb.entity.sys.vo
 * @date : 2023/11/10 14:43
 * @description :
 */
@Data
@Schema(name = "DepartmentNode", title = "单位组织", description = "单位组织节点实体类")
public class DepartmentNode {

    @Schema(description = "自增主键")
    private Long id;

    @Schema(description = "上级Id")
    private Long parentId;

    @Schema(description = "上级部门名称")
    private String parentName;

    @Schema(description = "部门名称")
    private String name;

    @Schema(description = "状态，0：启用，1禁用")
    private Integer status;

    @Schema(description = "备注")
    private String remarks;

    @Schema(description = "创建人Id")
    private Long creatorId;

    @Schema(description = "创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "修改人Id")
    private Long reviserId;

    @Schema(description = "修改时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime revisionTime;

    private List<DepartmentNode> children;

}
