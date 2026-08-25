package com.fitness.modules.stats.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "我的页仪表盘数据")
public class DashboardVO {

    @Schema(description = "最新体重(kg)，无记录为 null")
    private BigDecimal weightKg;

    @Schema(description = "总健身时长(分钟)")
    private Integer totalDurationMin;

    @Schema(description = "今日锻炼时长(分钟)")
    private Integer todayDurationMin;

    @Schema(description = "今日消耗热量(kcal)")
    private Integer todayCalories;

    @Schema(description = "今日摄入热量(kcal)，未接入数据源时为 null")
    private Integer intakeCalories;

    @Schema(description = "今日步数，未接入数据源时为 null")
    private Integer steps;
}
