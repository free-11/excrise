package com.fitness.modules.session.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "训练部位组数统计")
public class SessionMuscleStatVO {

    @Schema(description = "部位名称")
    private String name;

    @Schema(description = "作为主部位出现的组数")
    private Integer primarySets;

    @Schema(description = "作为辅助部位出现的组数")
    private Integer secondarySets;

    @Schema(description = "主练和辅助组数合计")
    private Integer totalSets;
}
