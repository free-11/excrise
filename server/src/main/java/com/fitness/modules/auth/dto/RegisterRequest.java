package com.fitness.modules.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "注册请求")
public class RegisterRequest {

    @NotBlank(message = "用户名不能为空")
    @Size(max = 32, message = "用户名最长 32 个字符")
    @Schema(description = "登录用户名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 64, message = "密码长度需在 6-64 位之间")
    @Schema(description = "登录密码（至少 6 位）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;

    @Size(max = 32, message = "昵称最长 32 个字符")
    @Schema(description = "昵称（可选，默认取用户名）")
    private String nickname;
}
