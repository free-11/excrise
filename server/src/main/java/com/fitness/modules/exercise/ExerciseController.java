package com.fitness.modules.exercise;

import com.fitness.common.ApiResponse;
import com.fitness.modules.exercise.dto.CreateExerciseRequest;
import com.fitness.modules.exercise.entity.Exercise;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "动作库")
@RestController
@RequestMapping("/api/v1/exercises")
@RequiredArgsConstructor
public class ExerciseController {

    private final ExerciseService exerciseService;

    @Operation(summary = "动作列表（内置+我的自定义）")
    @GetMapping
    public ApiResponse<List<Exercise>> list(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String muscleGroup) {
        return ApiResponse.ok(exerciseService.list(category, muscleGroup));
    }

    @GetMapping("/{id}")
    public ApiResponse<Exercise> detail(@PathVariable Long id) {
        return ApiResponse.ok(exerciseService.requireAccessible(id));
    }

    @Operation(summary = "创建自定义动作")
    @PostMapping
    public ApiResponse<Exercise> create(@Valid @RequestBody CreateExerciseRequest req) {
        return ApiResponse.ok(exerciseService.create(req));
    }

    @PutMapping("/{id}")
    public ApiResponse<Exercise> update(@PathVariable Long id, @Valid @RequestBody CreateExerciseRequest req) {
        return ApiResponse.ok(exerciseService.update(id, req));
    }

    @Operation(summary = "删除自定义动作")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        exerciseService.delete(id);
        return ApiResponse.ok();
    }
}
