package com.fitness.modules.weight.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("weights")
@Schema(description = "体重记录")
public class Weight {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    @Schema(description = "体重(kg)")
    private BigDecimal weightKg;

    @Schema(description = "记录日期")
    private LocalDate recordDate;

    private String note;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
