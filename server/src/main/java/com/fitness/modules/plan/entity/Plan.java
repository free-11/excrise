package com.fitness.modules.plan.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("plans")
@Schema(description = "训练计划")
public class Plan {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    @Schema(description = "计划名称")
    private String name;

    private String description;

    @Schema(description = "每周训练次数")
    private Integer frequencyPerWeek;

    /** 0否 1是 */
    private Integer isActive;

    /** 当前计划日，完成训练后自动推进，首日为 1。 */
    private Integer currentDayNo;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
