package com.fitness.modules.weight.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "新增体重记录请求")
public class CreateWeightRequest {

    @NotNull(message = "体重不能为空")
    @DecimalMin(value = "10.0", message = "体重不合法")
    @Schema(description = "体重(kg)")
    private BigDecimal weightKg;

    @Schema(description = "记录日期，默认今天")
    private LocalDate recordDate;

    private String note;
}
