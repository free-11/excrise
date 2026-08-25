package com.fitness.modules.plan.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@TableName("plan_days")
@Schema(description = "计划训练日")
public class PlanDay {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long planId;

    @Schema(description = "第几天(1-N)")
    private Integer dayNo;

    @Schema(description = "名称，如：胸+三头")
    private String name;
}
