package com.fitness.modules.session.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "追加组记录请求")
public class AddSetRequest {

    @NotNull(message = "动作不能为空")
    @Schema(description = "动作ID")
    private Long exerciseId;

    @Schema(description = "客户端幂等ID，用于断网重试去重")
    @Size(max = 64, message = "clientId too long")
    private String clientId;

    @Schema(description = "分组 warmup热身/training训练/stretch拉伸，默认training")
    private String groupType;

    @Schema(description = "重量(kg)，力量类必填")
    @DecimalMin(value = "0.0", message = "重量不能为负数")
    @Digits(integer = 4, fraction = 2, message = "重量格式不合法")
    private BigDecimal weightKg;

    @Schema(description = "次数")
    @Min(value = 1, message = "次数必须大于 0")
    @Max(value = 1000, message = "次数过大")
    private Integer reps;

    @Schema(description = "RPE 6-10")
    @DecimalMin(value = "6.0", message = "RPE 应在 6-10 之间")
    @DecimalMax(value = "10.0", message = "RPE 应在 6-10 之间")
    private BigDecimal rpe;

    @Schema(description = "有氧时长(秒)")
    @Min(value = 1, message = "时长必须大于 0")
    @Max(value = 86400, message = "时长过大")
    private Integer durationSec;

    @Schema(description = "有氧距离(km)")
    @DecimalMin(value = "0.0", message = "距离不能为负数")
    @Digits(integer = 4, fraction = 2, message = "距离格式不合法")
    private BigDecimal distanceKm;

    @Schema(description = "备注")
    private String note;
}
