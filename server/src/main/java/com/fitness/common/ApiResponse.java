package com.fitness.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一响应格式：{ code, data, message }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "统一响应")
public class ApiResponse<T> {

    @Schema(description = "业务码，0 表示成功")
    private int code;

    @Schema(description = "数据")
    private T data;

    @Schema(description = "提示信息")
    private String message;

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(0, data, "ok");
    }

    public static <T> ApiResponse<T> ok() {
        return new ApiResponse<>(0, null, "ok");
    }

    public static <T> ApiResponse<T> error(int code, String message) {
        return new ApiResponse<>(code, null, message);
    }
}
