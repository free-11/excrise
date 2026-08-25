package com.fitness.modules.plan.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "创建/更新计划请求")
public class CreatePlanRequest {

    @NotBlank(message = "计划名称不能为空")
    @Schema(description = "计划名称")
    private String name;

    private String description;

    @Schema(description = "每周训练次数")
    @NotNull(message = "Frequency is required")
    @Min(value = 1, message = "Frequency must be greater than 0")
    private Integer frequencyPerWeek;

    @Valid
    @NotEmpty(message = "At least one training day is required")
    private List<PlanDayRequest> days;

    @Data
    @Schema(description = "训练日")
    public static class PlanDayRequest {

        @Schema(description = "训练日名称，如：胸+三头")
        @NotBlank(message = "Training day name is required")
        private String name;

        @Valid
        @NotEmpty(message = "Training day must contain an exercise")
        private List<PlanItemRequest> items;
    }

    @Data
    @Schema(description = "动作项")
    public static class PlanItemRequest {

        @NotNull(message = "动作不能为空")
        private Long exerciseId;

        @Schema(description = "目标组数，默认3")
        @NotNull(message = "Sets are required")
        @Min(value = 1, message = "Sets must be greater than 0")
        private Integer sets;

        @Schema(description = "目标次数")
        @NotNull(message = "Target reps are required")
        @Min(value = 1, message = "Target reps must be greater than 0")
        private Integer repsTarget;
    }
}
