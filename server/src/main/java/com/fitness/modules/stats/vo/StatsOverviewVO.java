package com.fitness.modules.stats.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "统计总览")
public class StatsOverviewVO {

    @Schema(description = "总训练次数")
    private Integer totalSessions;

    @Schema(description = "总组数")
    private Integer totalSets;

    @Schema(description = "总容量(kg)")
    private BigDecimal totalVolume;

    @Schema(description = "总时长(分钟)")
    private Integer totalDurationMin;

    @Schema(description = "本周训练次数")
    private Integer weekSessions;

    @Schema(description = "本周组数")
    private Integer weekSets;

    @Schema(description = "本周容量(kg)")
    private BigDecimal weekVolume;

    @Schema(description = "总热量消耗(kcal)")
    private Integer totalCalories;

    @Schema(description = "本周热量消耗(kcal)")
    private Integer weekCalories;

    @Schema(description = "最近30天训练天数")
    private Integer recent30Days;
}
