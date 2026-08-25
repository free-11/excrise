package com.fitness.modules.exercise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "创建自定义动作")
public class CreateExerciseRequest {

    @NotBlank(message = "动作名称不能为空")
    @Size(max = 64, message = "动作名称最长 64 字符")
    private String name;

    @Schema(description = "阶段分类：热身/训练/拉伸")
    @Size(max = 32)
    private String category;

    @Size(max = 16)
    private String trackingType;

    @Schema(description = "目标肌群：胸/背/腿/肩/臂/核心/全身/臀/小腿/前臂")
    @Size(max = 32)
    private String muscleGroup;

    @Size(max = 32)
    private String equipment;

    @Size(max = 1000)
    private String description;

    private String imageUrl;
}
