package com.fitness.modules.session.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "训练会话详情")
public class SessionDetailVO {

    private Long id;

    private Long planId;

    private Long planDayId;

    private LocalDateTime startedAt;

    private LocalDateTime endedAt;

    @Schema(description = "时长(分钟)")
    private Integer durationMin;

    private String note;

    /** 1进行中 2已完成 */
    private Integer status;

    @Schema(description = "动作数")
    private Integer exerciseCount;

    @Schema(description = "总组数")
    private Integer totalSets;

    @Schema(description = "总容量(kg)")
    private BigDecimal totalVolume;

    @Schema(description = "估算热量消耗(kcal)")
    private Integer calories;

    @Schema(description = "本次训练涉及部位(主+次，按出现顺序去重)")
    private List<String> muscles;

    @Schema(description = "主训练部位(按出现顺序去重)")
    private List<String> primaryMuscles;

    @Schema(description = "次要训练部位(按出现顺序去重，已剔除主部位)")
    private List<String> secondaryMuscles;

    @Schema(description = "各训练部位的主练/辅助组数")
    private List<SessionMuscleStatVO> muscleStats;

    private List<SessionSetVO> sets;
}
