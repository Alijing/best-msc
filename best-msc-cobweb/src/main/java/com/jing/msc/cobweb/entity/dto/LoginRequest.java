package com.jing.msc.cobweb.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 登录请求参数
 *
 * @author jing
 */
@Data
@Schema(title = "登录请求参数", description = "用户登录提交的账号密码")
public class LoginRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "登录名", example = "admin", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "登录名不能为空")
    @Size(min = 2, max = 50, message = "登录名长度需在 2~50 之间")
    private String account;

    @Schema(description = "明文密码", example = "123456", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 50, message = "密码长度需在 6~50 之间")
    private String password;
}
