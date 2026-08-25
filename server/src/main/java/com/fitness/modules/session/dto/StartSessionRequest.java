package com.fitness.modules.session.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "开始训练请求")
public class StartSessionRequest {

    @Schema(description = "备注")
    private String note;

    @Schema(description = "计划ID；为空时自动使用当前启用计划")
    private Long planId;

    @Schema(description = "计划训练日ID；为空时使用计划当前训练日")
    private Long planDayId;
}
