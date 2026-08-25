package com.fitness.modules.user.vo;

import com.fitness.modules.user.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "用户资料")
public class UserVO {

    private Long id;
    private String nickname;
    private String avatarUrl;
    private Integer gender;
    private BigDecimal heightCm;
    private String targetGoal;

    public static UserVO from(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setNickname(user.getNickname());
        vo.setAvatarUrl(user.getAvatarUrl());
        vo.setGender(user.getGender());
        vo.setHeightCm(user.getHeightCm());
        vo.setTargetGoal(user.getTargetGoal());
        return vo;
    }
}
