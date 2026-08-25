package com.fitness.modules.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("users")
@Schema(description = "用户")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录用户名（唯一） */
    private String username;

    /** BCrypt 密码哈希 */
    private String passwordHash;

    private String nickname;

    private String avatarUrl;

    /** 0未知 1男 2女 */
    private Integer gender;

    /** 身高 cm */
    private BigDecimal heightCm;

    /** 目标：增肌/减脂/力量 */
    private String targetGoal;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
