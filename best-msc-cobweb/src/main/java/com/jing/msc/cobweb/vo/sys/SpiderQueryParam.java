package com.jing.msc.cobweb.vo.sys;

import com.jing.common.core.base.PagingRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : jing
 * @since : 2024/11/18 15:38
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "SpiderQueryParam", title = "系统菜单", description = "前端路由实体")
public class SpiderQueryParam extends PagingRequest {

    private Long departmentId;

    private String name;

    private String account;

}
