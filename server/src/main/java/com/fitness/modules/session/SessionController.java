package com.fitness.modules.session;

import com.fitness.common.ApiResponse;
import com.fitness.common.PageResult;
import com.fitness.modules.session.dto.AddSetRequest;
import com.fitness.modules.session.dto.StartSessionRequest;
import com.fitness.modules.session.dto.UpdateSetRequest;
import com.fitness.modules.session.entity.Session;
import com.fitness.modules.session.entity.SessionSet;
import com.fitness.modules.session.vo.SessionDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "训练会话")
@RestController
@RequestMapping("/api/v1/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final SessionService sessionService;

    @Operation(summary = "开始训练（已有进行中会话则返回当前）")
    @PostMapping
    public ApiResponse<Session> start(@RequestBody(required = false) StartSessionRequest req) {
        return ApiResponse.ok(sessionService.start(req));
    }

    @Operation(summary = "当前进行中的训练")
    @GetMapping("/current")
    public ApiResponse<SessionDetailVO> current() {
        return ApiResponse.ok(sessionService.current());
    }

    @Operation(summary = "追加一组")
    @PostMapping("/{id}/sets")
    public ApiResponse<SessionSet> addSet(@PathVariable Long id, @Valid @RequestBody AddSetRequest req) {
        return ApiResponse.ok(sessionService.addSet(id, req));
    }

    @Operation(summary = "Update one recorded set")
    @PutMapping("/{id}/sets/{setId}")
    public ApiResponse<SessionSet> updateSet(
            @PathVariable Long id,
            @PathVariable Long setId,
            @Valid @RequestBody UpdateSetRequest req) {
        return ApiResponse.ok(sessionService.updateSet(id, setId, req));
    }

    @Operation(summary = "删除一组")
    @DeleteMapping("/{id}/sets/{setId}")
    public ApiResponse<Void> deleteSet(@PathVariable Long id, @PathVariable Long setId) {
        sessionService.deleteSet(id, setId);
        return ApiResponse.ok();
    }

    @Operation(summary = "结束训练")
    @PostMapping("/{id}/finish")
    public ApiResponse<Session> finish(@PathVariable Long id) {
        return ApiResponse.ok(sessionService.finish(id));
    }

    @Operation(summary = "训练详情")
    @GetMapping("/{id}")
    public ApiResponse<SessionDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.ok(sessionService.detail(id));
    }

    @Operation(summary = "训练历史（分页）")
    @GetMapping
    public ApiResponse<PageResult<SessionDetailVO>> history(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        if (page < 1 || size < 1 || size > 50) {
            throw new com.fitness.common.BusinessException("分页参数不合法：size 需在 1 到 50 之间");
        }
        return ApiResponse.ok(sessionService.history(page, size));
    }

    @Operation(summary = "删除训练")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        sessionService.delete(id);
        return ApiResponse.ok();
    }
}
