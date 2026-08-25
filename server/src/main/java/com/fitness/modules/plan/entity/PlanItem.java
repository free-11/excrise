package com.fitness.modules.plan.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@TableName("plan_items")
@Schema(description = "计划动作项")
public class PlanItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long planDayId;

    private Long exerciseId;

    @Schema(description = "目标组数")
    private Integer sets;

    @Schema(description = "目标次数")
    private Integer repsTarget;

    private Integer sortOrder;
}
