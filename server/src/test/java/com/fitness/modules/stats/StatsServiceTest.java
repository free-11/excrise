package com.fitness.modules.stats;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.fitness.common.CaloriesCalculator;
import com.fitness.modules.plan.mapper.PlanDayMapper;
import com.fitness.modules.session.entity.Session;
import com.fitness.modules.session.entity.SessionSet;
import com.fitness.modules.session.mapper.SessionMapper;
import com.fitness.modules.session.mapper.SessionSetMapper;
import com.fitness.modules.stats.vo.DailyCaloriesVO;
import com.fitness.modules.stats.vo.DailyVolumeVO;
import com.fitness.modules.weight.mapper.WeightMapper;
import com.fitness.modules.stats.vo.OneRmVO;
import com.fitness.modules.stats.vo.StatsOverviewVO;
import com.fitness.security.UserContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatsServiceTest {

    @Mock
    private SessionMapper sessionMapper;
    @Mock
    private SessionSetMapper sessionSetMapper;
    @Mock
    private WeightMapper weightMapper;
    @Mock
    private CaloriesCalculator caloriesCalculator;
    @Mock
    private PlanDayMapper planDayMapper;

    private StatsService service;

    @BeforeEach
    void setUp() {
        service = new StatsService(sessionMapper, sessionSetMapper, weightMapper, caloriesCalculator, planDayMapper);
        UserContext.set(1L);
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    void overview_汇总总数与本周数据() {
        LocalDate today = LocalDate.now();
        // 本周一之后一天：无论当天周几，都落在本周一 00:00 之后
        LocalDateTime thisWeek = today.with(DayOfWeek.MONDAY).plusDays(1).atTime(10, 0);
        Session s1 = session(1L, 2, today.minusDays(30).atTime(10, 0)); // 30 天前：不计入 30 天活跃
        Session s2 = session(2L, 2, thisWeek);                          // 本周内
        // selectList 仅返回已完成训练，模拟 SQL 的 status=2 过滤（进行中不计入）
        when(sessionMapper.selectList(any(Wrapper.class))).thenReturn(List.of(s1, s2));
        // overview 内会调用两次 loadSets：第一次全量、第二次仅本周，按调用顺序依次返回
        when(sessionSetMapper.selectList(any(Wrapper.class))).thenReturn(
                List.of(
                        set(1L, 60, 10),   // s1: 600
                        set(1L, 70, 5),    // s1: 350
                        set(2L, 40, 12)    // s2: 480
                ),
                List.of(
                        set(2L, 40, 12)    // 本周: 480
                ));

        StatsOverviewVO vo = service.overview();

        assertEquals(2, vo.getTotalSessions());
        assertEquals(3, vo.getTotalSets());
        assertEquals(BigDecimal.valueOf(600 + 350 + 480), vo.getTotalVolume());
        assertEquals(1, vo.getWeekSessions());
        assertEquals(1, vo.getWeekSets());
        assertEquals(BigDecimal.valueOf(480), vo.getWeekVolume());
        assertEquals(1, vo.getRecent30Days());
    }

    @Test
    void volumeTrend_返回完整天数序列_容量按日聚合() {
        LocalDate today = LocalDate.now();
        Session s1 = session(1L, 2, today.atTime(10, 0));
        Session s2 = session(2L, 2, today.atTime(20, 0));
        Session s3 = session(3L, 2, today.minusDays(3).atTime(9, 0));
        when(sessionMapper.selectList(any(Wrapper.class))).thenReturn(List.of(s1, s2, s3));
        when(sessionSetMapper.selectList(any(Wrapper.class))).thenReturn(List.of(
                set(1L, 60, 10), // today 600
                set(2L, 40, 12), // today 480
                set(3L, 50, 8)   // 3 days ago 400
        ));

        List<DailyVolumeVO> trend = service.volumeTrend(7);

        assertEquals(7, trend.size());
        assertEquals(today.minusDays(6), trend.get(0).getDate());
        assertEquals(today, trend.get(6).getDate());
        assertEquals(BigDecimal.valueOf(600 + 480), trend.get(6).getVolume());
        assertEquals(2, trend.get(6).getSessionCount());
        assertEquals(BigDecimal.valueOf(400), trend.get(3).getVolume());
        assertEquals(1, trend.get(3).getSessionCount());
        assertEquals(BigDecimal.ZERO, trend.get(0).getVolume());
    }

    @Test
    void oneRmTrend_按Epley公式计算_同日取最大() {
        LocalDate today = LocalDate.now();
        Session s1 = session(1L, 2, today.atTime(10, 0));
        Session s2 = session(2L, 2, today.atTime(20, 0));
        Session s3 = session(3L, 2, today.minusDays(2).atTime(9, 0));
        when(sessionMapper.selectList(any(Wrapper.class))).thenReturn(List.of(s1, s2, s3));
        when(sessionSetMapper.selectList(any(Wrapper.class))).thenReturn(List.of(
                set(1L, 60, 10),  // today: 60*(1+10/30)=80.0
                set(2L, 70, 5),   // today: 70*(1+5/30)=81.7
                set(3L, 100, 1)   // 2 days ago: 100*(1+1/30)=103.3
        ));

        List<OneRmVO> points = service.oneRmTrend(9L, 7);

        assertEquals(2, points.size());
        // 按日期升序
        assertEquals(today.minusDays(2), points.get(0).getDate());
        assertEquals(today, points.get(1).getDate());
        // 同日取最大 81.7
        assertEquals(BigDecimal.valueOf(70)
                .multiply(BigDecimal.ONE.add(BigDecimal.valueOf(5).divide(BigDecimal.valueOf(30), 4, RoundingMode.HALF_UP)))
                .setScale(1, RoundingMode.HALF_UP), points.get(1).getOneRm());
        assertEquals(BigDecimal.valueOf(100)
                .multiply(BigDecimal.ONE.add(BigDecimal.ONE.divide(BigDecimal.valueOf(30), 4, RoundingMode.HALF_UP)))
                .setScale(1, RoundingMode.HALF_UP), points.get(0).getOneRm());
    }

    @Test
    void oneRmTrend_无数据返回空列表() {
        when(sessionMapper.selectList(any(Wrapper.class))).thenReturn(List.of());

        List<OneRmVO> points = service.oneRmTrend(9L, 7);

        assertTrue(points.isEmpty());
    }

    @Test
    void calendarByMonth_每日热量与时长聚合() {
        LocalDate today = LocalDate.now();
        Session s1 = session(1L, 2, today.atTime(10, 0));
        s1.setDurationMin(60);
        Session s2 = session(2L, 2, today.atTime(20, 0));
        s2.setDurationMin(30);
        Session s3 = session(3L, 2, today.minusDays(2).atTime(9, 0));
        s3.setDurationMin(45);
        when(sessionMapper.selectList(any(Wrapper.class))).thenReturn(List.of(s1, s2, s3));
        when(sessionSetMapper.selectList(any(Wrapper.class))).thenReturn(List.of());
        when(caloriesCalculator.latestWeightKg(any(Long.class))).thenReturn(BigDecimal.valueOf(65));
        when(caloriesCalculator.calc(any(), anyInt(), anyInt(), anyInt())).thenAnswer(inv -> {
            int dur = inv.getArgument(1);
            return (int) Math.round(65.0 * dur * 0.0175 * 5.0);
        });

        List<DailyCaloriesVO> list = service.calendarByMonth(today.getYear(), today.getMonthValue());

        // 两天：今天两场合计 90 分钟，前天 45 分钟
        assertEquals(2, list.size());
        assertEquals(today.minusDays(2), list.get(0).getDate());
        assertEquals(45, list.get(0).getDurationMin());
        assertTrue(list.get(0).getCalories() > 0);
        assertEquals(today, list.get(1).getDate());
        assertEquals(90, list.get(1).getDurationMin());
        assertTrue(list.get(1).getCalories() > 0);
    }

    @Test
    void calendarByMonth_优先展示用户填写的训练名称() {
        LocalDate today = LocalDate.now();
        Session named = session(1L, 2, today.atTime(10, 0));
        named.setNote("  胸部力量  ");
        Session unnamed = session(2L, 2, today.atTime(20, 0));
        when(sessionMapper.selectList(any(Wrapper.class))).thenReturn(List.of(named, unnamed));
        when(sessionSetMapper.selectList(any(Wrapper.class))).thenReturn(List.of());
        when(caloriesCalculator.latestWeightKg(any(Long.class))).thenReturn(BigDecimal.valueOf(65));
        when(caloriesCalculator.calc(any(), anyInt(), anyInt(), anyInt())).thenReturn(100);

        List<DailyCaloriesVO> list = service.calendarByMonth(today.getYear(), today.getMonthValue());

        assertEquals(List.of("胸部力量", "训练"), list.get(0).getTrainingNames());
    }

    private Session session(Long id, int status, LocalDateTime startedAt) {
        Session s = new Session();
        s.setId(id);
        s.setUserId(1L);
        s.setStatus(status);
        s.setStartedAt(startedAt);
        s.setDurationMin(60);
        return s;
    }

    private SessionSet set(Long sessionId, int weight, int reps) {
        SessionSet set = new SessionSet();
        set.setId(sessionId * 100 + reps);
        set.setSessionId(sessionId);
        set.setExerciseId(9L);
        set.setSetNo(1);
        set.setWeightKg(BigDecimal.valueOf(weight));
        set.setReps(reps);
        return set;
    }
}
