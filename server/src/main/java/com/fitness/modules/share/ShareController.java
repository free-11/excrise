package com.fitness.modules.share;

import com.fitness.common.ApiResponse;
import com.fitness.modules.session.vo.SessionDetailVO;
import com.fitness.modules.share.vo.ShareLinkVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "数据分享")
@RestController
@RequestMapping("/api/v1/shares")
@RequiredArgsConstructor
public class ShareController {
    private final ShareService shareService;

    @PostMapping("/sessions/{sessionId}")
    public ApiResponse<ShareLinkVO> create(@PathVariable Long sessionId) {
        return ApiResponse.ok(shareService.createForSession(sessionId));
    }

    @GetMapping("/{token}")
    public ApiResponse<SessionDetailVO> resolve(@PathVariable String token) {
        return ApiResponse.ok(shareService.resolve(token));
    }
}
