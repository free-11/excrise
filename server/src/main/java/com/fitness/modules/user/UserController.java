package com.fitness.modules.user;

import com.fitness.common.ApiResponse;
import com.fitness.modules.user.dto.UpdateProfileRequest;
import com.fitness.modules.user.entity.User;
import com.fitness.modules.user.mapper.UserMapper;
import com.fitness.modules.user.vo.UserVO;
import com.fitness.security.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户")
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserMapper userMapper;

    @Operation(summary = "获取我的资料")
    @GetMapping("/me")
    public ApiResponse<UserVO> me() {
        return ApiResponse.ok(UserVO.from(userMapper.selectById(UserContext.getUserId())));
    }

    @Operation(summary = "更新我的资料")
    @PutMapping("/me")
    public ApiResponse<UserVO> update(@Valid @RequestBody UpdateProfileRequest req) {
        User user = userMapper.selectById(UserContext.getUserId());
        BeanUtils.copyProperties(req, user, "id", "deleted", "createdAt", "updatedAt");
        userMapper.updateById(user);
        return ApiResponse.ok(UserVO.from(user));
    }
}
