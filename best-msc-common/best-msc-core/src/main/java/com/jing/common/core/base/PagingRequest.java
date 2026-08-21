package com.jing.common.core.base;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author : jing
 * @projectName : best-msc
 * @date : 2026/8/21
 * @description : 分页请求参数基类
 */
@Data
@Schema(description = "分页请求参数")
public class PagingRequest {

    @Schema(description = "当前页", example = "1")
    private Integer pageIndex;

    @Schema(description = "每页条数", example = "10")
    private Integer pageSize;

}
