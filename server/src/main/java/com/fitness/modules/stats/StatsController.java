package com.fitness.modules.stats;

import com.fitness.common.ApiResponse;
import com.fitness.modules.session.SessionService;
import com.fitness.modules.session.vo.SessionDetailVO;
import com.fitness.modules.stats.vo.DailyCaloriesVO;
import com.fitness.modules.stats.vo.DailyVolumeVO;
import com.fitness.modules.stats.vo.DashboardVO;
import com.fitness.modules.stats.vo.OneRmVO;
import com.fitness.modules.stats.vo.StatsOverviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "统计")
@RestController
@RequestMapping("/api/v1/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;
    private final SessionService sessionService;

    @Operation(summary = "统计总览")
    @GetMapping("/overview")
    public ApiResponse<StatsOverviewVO> overview() {
        return ApiResponse.ok(statsService.overview());
    }

    @Operation(summary = "我的页仪表盘（体重/健身时间/摄入/步数）")
    @GetMapping("/dashboard")
    public ApiResponse<DashboardVO> dashboard() {
        return ApiResponse.ok(statsService.dashboard());
    }

    @Operation(summary = "某天的已完成训练（日历点击查看）")
    @GetMapping("/day")
    public ApiResponse<List<SessionDetailVO>> day(@RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ApiResponse.ok(sessionService.listByDate(date));
    }

    @Operation(summary = "近 N 天训练容量趋势")
    @GetMapping("/volume")
    public ApiResponse<List<DailyVolumeVO>> volume(
            @RequestParam(defaultValue = "30") int days) {
        return ApiResponse.ok(statsService.volumeTrend(Math.max(1, Math.min(days, 365))));
    }

    @Operation(summary = "指定月每日热量消耗")
    @GetMapping("/calendar")
    public ApiResponse<List<DailyCaloriesVO>> calendar(
            @RequestParam int year,
            @RequestParam int month) {
        return ApiResponse.ok(statsService.calendarByMonth(year, month));
    }

    @Operation(summary = "动作 1RM 曲线")
    @GetMapping("/one-rm")
    public ApiResponse<List<OneRmVO>> oneRm(
            @RequestParam Long exerciseId,
            @RequestParam(defaultValue = "90") int days) {
        return ApiResponse.ok(statsService.oneRmTrend(exerciseId, Math.max(1, Math.min(days, 365))));
    }
}
