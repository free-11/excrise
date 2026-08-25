package com.fitness.modules.session.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("session_sets")
@Schema(description = "组记录")
public class SessionSet {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sessionId;

    private Long exerciseId;

    /** 客户端生成的幂等键，允许断网重试而不重复落库。 */
    private String clientId;

    /** Snapshot fields keep history readable after a custom exercise is deleted. */
    private String exerciseNameSnapshot;
    private String muscleGroupSnapshot;
    private String muscleSecondarySnapshot;
    private String trackingTypeSnapshot;

    @Schema(description = "该动作第几组")
    private Integer setNo;

    @Schema(description = "分组 warmup热身/training训练/stretch拉伸")
    private String groupType;

    @Schema(description = "重量(kg)")
    private BigDecimal weightKg;

    @Schema(description = "次数")
    private Integer reps;

    @Schema(description = "RPE 6-10")
    private BigDecimal rpe;

    @Schema(description = "有氧时长(秒)")
    private Integer durationSec;

    @Schema(description = "有氧距离(km)")
    private BigDecimal distanceKm;

    private String note;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
