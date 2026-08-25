package com.fitness.modules.weight;

import com.fitness.common.ApiResponse;
import com.fitness.common.PageResult;
import com.fitness.modules.weight.dto.CreateWeightRequest;
import com.fitness.modules.weight.entity.Weight;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "体重记录")
@RestController
@RequestMapping("/api/v1/weights")
@RequiredArgsConstructor
public class WeightController {

    private final WeightService weightService;

    @Operation(summary = "新增体重记录")
    @PostMapping
    public ApiResponse<Weight> add(@Valid @RequestBody CreateWeightRequest req) {
        return ApiResponse.ok(weightService.add(req));
    }

    @Operation(summary = "体重记录列表（分页）")
    @GetMapping
    public ApiResponse<PageResult<Weight>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        return ApiResponse.ok(weightService.list(page, size));
    }

    @Operation(summary = "删除体重记录")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        weightService.delete(id);
        return ApiResponse.ok();
    }
}
