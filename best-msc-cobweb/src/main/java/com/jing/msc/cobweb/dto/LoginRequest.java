package com.jing.msc.cobweb.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 登录请求参数
 */
@Schema(title = "登录请求参数", description = "用户登录提交的账号密码")
public record LoginRequest(
        @Schema(description = "登录名", example = "admin", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "登录名不能为空")
        @Size(min = 2, max = 50, message = "登录名长度需在 2~50 之间")
        String account,
        @Schema(description = "明文密码", example = "123456", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "密码不能为空")
        @Size(min = 6, max = 50, message = "密码长度需在 6~50 之间")
        String password
) {
}
