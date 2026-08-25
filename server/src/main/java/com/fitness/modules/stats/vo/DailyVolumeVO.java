package com.fitness.modules.stats.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "每日容量")
public class DailyVolumeVO {

    private LocalDate date;

    @Schema(description = "当日训练容量(kg)")
    private BigDecimal volume;

    @Schema(description = "当日训练次数")
    private Integer sessionCount;
}
