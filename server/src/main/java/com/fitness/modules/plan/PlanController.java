package com.fitness.modules.plan;

import com.fitness.common.ApiResponse;
import com.fitness.modules.plan.dto.CreatePlanRequest;
import com.fitness.modules.plan.entity.Plan;
import com.fitness.modules.plan.vo.PlanDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "训练计划")
@RestController
@RequestMapping("/api/v1/plans")
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;

    @Operation(summary = "创建计划")
    @PostMapping
    public ApiResponse<Plan> create(@Valid @RequestBody CreatePlanRequest req) {
        return ApiResponse.ok(planService.create(req));
    }

    @Operation(summary = "计划列表")
    @GetMapping
    public ApiResponse<List<Plan>> list() {
        return ApiResponse.ok(planService.list());
    }

    @Operation(summary = "当前启用计划")
    @GetMapping("/active")
    public ApiResponse<PlanDetailVO> active() {
        return ApiResponse.ok(planService.active());
    }

    @Operation(summary = "计划详情")
    @GetMapping("/{id}")
    public ApiResponse<PlanDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.ok(planService.detail(id));
    }

    @Operation(summary = "更新计划")
    @PutMapping("/{id}")
    public ApiResponse<Plan> update(@PathVariable Long id, @Valid @RequestBody CreatePlanRequest req) {
        return ApiResponse.ok(planService.update(id, req));
    }

    @Operation(summary = "启用计划")
    @PostMapping("/{id}/activate")
    public ApiResponse<Void> activate(@PathVariable Long id) {
        planService.activate(id);
        return ApiResponse.ok();
    }

    @Operation(summary = "删除计划")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        planService.delete(id);
        return ApiResponse.ok();
    }
}
