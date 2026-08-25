package com.fitness.modules.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "更新用户资料")
public class UpdateProfileRequest {

    @Size(max = 64, message = "昵称最长 64 字符")
    private String nickname;

    private String avatarUrl;

    /** 0未知 1男 2女 */
    private Integer gender;

    @DecimalMin(value = "100", message = "身高最小 100cm")
    @DecimalMax(value = "250", message = "身高最大 250cm")
    private BigDecimal heightCm;

    @Size(max = 32, message = "目标最长 32 字符")
    private String targetGoal;
}
