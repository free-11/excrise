package com.fitness.modules.stats.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "每日热量消耗")
public class DailyCaloriesVO {

    @Schema(description = "日期")
    private LocalDate date;

    @Schema(description = "当日热量消耗(kcal)")
    private Integer calories;

    @Schema(description = "当日锻炼时长(分钟)")
    private Integer durationMin;

    @Schema(description = "当日训练名称列表")
    private List<String> trainingNames;
}
