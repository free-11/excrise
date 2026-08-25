package com.fitness.modules.stats.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "1RM 估算点")
public class OneRmVO {

    private LocalDate date;

    @Schema(description = "当日最大估算1RM(kg)，Epley公式")
    private BigDecimal oneRm;
}
