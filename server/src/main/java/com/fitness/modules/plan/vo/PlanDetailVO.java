package com.fitness.modules.plan.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "训练计划详情")
public class PlanDetailVO {

    private Long id;

    private String name;

    private String description;

    private Integer frequencyPerWeek;

    /** 0否 1是 */
    private Integer isActive;

    /** 当前应训练的计划日编号。 */
    private Integer currentDayNo;

    private List<PlanDayVO> days;

    @Data
    @Schema(description = "训练日")
    public static class PlanDayVO {

        private Long id;

        private Integer dayNo;

        private String name;

        private List<PlanItemVO> items;
    }

    @Data
    @Schema(description = "动作项")
    public static class PlanItemVO {

        private Long id;

        private Long exerciseId;

        @Schema(description = "动作名称")
        private String exerciseName;

        private Integer sets;

        private Integer repsTarget;
    }
}
