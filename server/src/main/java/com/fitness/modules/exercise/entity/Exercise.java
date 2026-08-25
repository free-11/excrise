package com.fitness.modules.exercise.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("exercises")
@Schema(description = "健身动作")
public class Exercise {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "动作名称")
    private String name;

    @Schema(description = "英文名称")
    private String nameEn;

    /** 热身/训练/拉伸 */
    private String category;
    private String trackingType;

    /** 胸/背/腿/肩/臂/核心/全身/臀 */
    private String muscleGroup;

    /** 次要部位（逗号分隔，如 "肩,臂"），主部位见 muscleGroup */
    private String muscleSecondary;

    /** 杠铃/哑铃/器械/自重/绳索/壶铃/其他 */
    private String equipment;

    private String description;

    private String imageUrl;

    /** 0内置 1用户自定义 */
    private Integer isCustom;

    /** 自定义动作归属用户；内置为 NULL */
    private Long userId;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
