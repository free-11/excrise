package com.fitness.modules.session.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "组记录视图")
public class SessionSetVO {

    private Long id;

    private Long exerciseId;

    @Schema(description = "动作名称")
    private String exerciseName;
    private String trackingType;

    @Schema(description = "训练时记录的主部位")
    private String muscleGroup;

    @Schema(description = "训练时记录的辅助部位")
    private String muscleSecondary;

    @Schema(description = "该动作第几组")
    private Integer setNo;

    @Schema(description = "分组 warmup热身/training训练/stretch拉伸")
    private String groupType;

    @Schema(description = "重量(kg)")
    private BigDecimal weightKg;

    @Schema(description = "次数")
    private Integer reps;

    @Schema(description = "RPE")
    private BigDecimal rpe;

    @Schema(description = "有氧时长(秒)")
    private Integer durationSec;

    @Schema(description = "有氧距离(km)")
    private BigDecimal distanceKm;

    private String note;
}
