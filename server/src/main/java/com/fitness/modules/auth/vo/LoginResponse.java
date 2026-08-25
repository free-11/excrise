package com.fitness.modules.auth.vo;

import com.fitness.modules.user.vo.UserVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "登录结果")
public class LoginResponse {

    @Schema(description = "JWT 令牌")
    private String token;

    @Schema(description = "用户信息")
    private UserVO user;
}
