package com.jing.msc.cobweb.vo.sys;

import com.jing.common.core.base.PagingRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author : jing
 * @projectName : best-msc
 * @packageName : com.jing.msc.cobweb.entity.sys.vo
 * @date : 2023/11/10 16:04
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(name = "DepartmentQuery", title = "单位组织", description = "单位组织查询对象")
public class DepartmentQuery extends PagingRequest {

   @Schema(description = "上级Id")
    private List<Long> ids;

   @Schema(description = "上级Id")
    private Long parentId;

   @Schema(description = "单位组织名称")
    private String name;

}
