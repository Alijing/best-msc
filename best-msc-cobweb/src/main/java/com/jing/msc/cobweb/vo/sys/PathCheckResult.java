package com.jing.msc.cobweb.vo.sys;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 菜单路径唯一性校验结果
 */
@Schema(description = "路径唯一性校验结果")
public record PathCheckResult(
        @Schema(description = "是否可用")
        boolean usable,
        @Schema(description = "说明")
        String message
) {

    public static PathCheckResult ok() {
        return new PathCheckResult(true, "路径可用");
    }

    public static PathCheckResult conflict(String message) {
        return new PathCheckResult(false, message);
    }
}
