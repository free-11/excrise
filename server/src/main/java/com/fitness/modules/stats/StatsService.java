package com.fitness.modules.stats;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fitness.common.CaloriesCalculator;
import com.fitness.modules.plan.mapper.PlanDayMapper;
import com.fitness.modules.session.entity.Session;
import com.fitness.modules.session.entity.SessionSet;
import com.fitness.modules.session.mapper.SessionMapper;
import com.fitness.modules.session.mapper.SessionSetMapper;
import com.fitness.modules.stats.vo.DailyCaloriesVO;
import com.fitness.modules.stats.vo.DailyVolumeVO;
import com.fitness.modules.stats.vo.DashboardVO;
import com.fitness.modules.stats.vo.OneRmVO;
import com.fitness.modules.stats.vo.StatsOverviewVO;
import com.fitness.modules.weight.entity.Weight;
import com.fitness.modules.weight.mapper.WeightMapper;
import com.fitness.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final SessionMapper sessionMapper;
    private final SessionSetMapper sessionSetMapper;
    private final WeightMapper weightMapper;
    private final CaloriesCalculator caloriesCalculator;
    private final PlanDayMapper planDayMapper;

    /** 我的页仪表盘：体重 / 健身时间 / 摄入 / 步数 */
    public DashboardVO dashboard() {
        Long userId = UserContext.getUserId();
        DashboardVO vo = new DashboardVO();

        // 最新体重（无记录返回 null）
        List<Weight> weights = weightMapper.selectList(new LambdaQueryWrapper<Weight>()
                .eq(Weight::getUserId, userId)
                .orderByDesc(Weight::getRecordDate)
                .last("LIMIT 1"));
        vo.setWeightKg(weights.isEmpty() ? null : weights.get(0).getWeightKg());

        // 总健身时长
        vo.setTotalDurationMin(overview().getTotalDurationMin());

        // 今日锻炼时长与消耗：今日已完成训练按最近体重 + 三类时长细分估算
        LocalDate today = LocalDate.now();
        List<Session> todaySessions = sessionMapper.selectList(new LambdaQueryWrapper<Session>()
                .eq(Session::getUserId, userId)
                .eq(Session::getStatus, 2)
                .ge(Session::getStartedAt, today.atStartOfDay()));
        List<SessionSet> todaySets = loadSets(todaySessions);
        Map<Long, int[]> todayMinutesMap = minutesByTypeBySession(todaySets);
        BigDecimal weightKg = caloriesCalculator.latestWeightKg(userId);
        int todayDurationMin = 0;
        int todayCalories = 0;
        for (Session s : todaySessions) {
            int dur = s.getDurationMin() == null ? 0 : s.getDurationMin();
            todayDurationMin += dur;
            todayCalories += caloriesOf(weightKg, dur, todayMinutesMap.getOrDefault(s.getId(), new int[3]));
        }
        vo.setTodayDurationMin(todayDurationMin);
        vo.setTodayCalories(todayCalories);

        // 摄入 / 步数：尚未接入数据源，预留 null
        vo.setIntakeCalories(null);
        vo.setSteps(null);
        return vo;
    }

    /** 统计总览 */
    public StatsOverviewVO overview() {
        Long userId = UserContext.getUserId();
        List<Session> sessions = sessionMapper.selectList(new LambdaQueryWrapper<Session>()
                .eq(Session::getUserId, userId)
                .eq(Session::getStatus, 2));
        List<SessionSet> allSets = loadSets(sessions);

        StatsOverviewVO vo = new StatsOverviewVO();
        vo.setTotalSessions(sessions.size());
        vo.setTotalSets(allSets.size());
        vo.setTotalVolume(totalVolume(allSets));
        vo.setTotalDurationMin(sessions.stream()
                .mapToInt(s -> s.getDurationMin() == null ? 0 : s.getDurationMin())
                .sum());

        LocalDateTime weekStart = LocalDate.now().with(DayOfWeek.MONDAY).atStartOfDay();
        List<Session> weekSessions = sessions.stream()
                .filter(s -> !s.getStartedAt().isBefore(weekStart))
                .toList();
        List<SessionSet> weekSets = loadSets(weekSessions);
        vo.setWeekSessions(weekSessions.size());
        vo.setWeekSets(weekSets.size());
        vo.setWeekVolume(totalVolume(weekSets));

        // 热量：按最近体重 + 三类时长细分估算（总/本周）
        BigDecimal weightKg = caloriesCalculator.latestWeightKg(userId);
        Map<Long, int[]> minutesMap = minutesByTypeBySession(allSets);
        int totalCalories = 0;
        int weekCalories = 0;
        for (Session s : sessions) {
            int c = caloriesOf(weightKg,
                    s.getDurationMin() == null ? 0 : s.getDurationMin(),
                    minutesMap.getOrDefault(s.getId(), new int[3]));
            totalCalories += c;
            if (!s.getStartedAt().isBefore(weekStart)) {
                weekCalories += c;
            }
        }
        vo.setTotalCalories(totalCalories);
        vo.setWeekCalories(weekCalories);

        LocalDate monthAgo = LocalDate.now().minusDays(29);
        vo.setRecent30Days((int) sessions.stream()
                .filter(s -> !s.getStartedAt().toLocalDate().isBefore(monthAgo))
                .map(s -> s.getStartedAt().toLocalDate())
                .distinct()
                .count());
        return vo;
    }

    /** 近 N 天每日训练容量 */
    public List<DailyVolumeVO> volumeTrend(int days) {
        Long userId = UserContext.getUserId();
        LocalDate start = LocalDate.now().minusDays(days - 1L);
        List<Session> sessions = sessionMapper.selectList(new LambdaQueryWrapper<Session>()
                .eq(Session::getUserId, userId)
                .eq(Session::getStatus, 2)
                .ge(Session::getStartedAt, start.atStartOfDay()));
        List<SessionSet> allSets = loadSets(sessions);
        Map<Long, LocalDate> dateBySession = sessions.stream()
                .collect(Collectors.toMap(Session::getId, s -> s.getStartedAt().toLocalDate()));

        Map<LocalDate, List<SessionSet>> setsByDate = allSets.stream()
                .collect(Collectors.groupingBy(s -> dateBySession.get(s.getSessionId())));
        setsByDate.remove(null);

        List<DailyVolumeVO> result = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            LocalDate date = start.plusDays(i);
            DailyVolumeVO vo = new DailyVolumeVO();
            vo.setDate(date);
            List<SessionSet> daySets = setsByDate.getOrDefault(date, List.of());
            vo.setVolume(totalVolume(daySets));
            long count = sessions.stream().filter(s -> date.equals(dateBySession.get(s.getId()))).count();
            vo.setSessionCount((int) count);
            result.add(vo);
        }
        return result;
    }

    /** 指定月每天热量消耗（仅含训练日） */
    public List<DailyCaloriesVO> calendarByMonth(int year, int month) {
        Long userId = UserContext.getUserId();
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.plusMonths(1);
        List<Session> sessions = sessionMapper.selectList(new LambdaQueryWrapper<Session>()
                .eq(Session::getUserId, userId)
                .eq(Session::getStatus, 2)
                .ge(Session::getStartedAt, start.atStartOfDay())
                .lt(Session::getStartedAt, end.atStartOfDay()));
        if (sessions.isEmpty()) {
            return List.of();
        }
        List<SessionSet> allSets = loadSets(sessions);
        Map<Long, int[]> minutesMap = minutesByTypeBySession(allSets);
        BigDecimal weightKg = caloriesCalculator.latestWeightKg(userId);

        // 训练名称：优先计划日名称，其次该会话首个动作名，兜底"训练"
        Map<Long, String> planDayNameById = new HashMap<>();
        List<Long> planDayIds = sessions.stream()
                .map(Session::getPlanDayId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (!planDayIds.isEmpty()) {
            planDayMapper.selectBatchIds(planDayIds)
                    .forEach(pd -> planDayNameById.put(pd.getId(), pd.getName()));
        }
        Map<Long, String> firstExerciseBySession = new HashMap<>();
        for (SessionSet st : allSets) {
            firstExerciseBySession.putIfAbsent(st.getSessionId(), st.getExerciseNameSnapshot());
        }

        Map<LocalDate, Integer> calByDate = new TreeMap<>();
        Map<LocalDate, Integer> minByDate = new TreeMap<>();
        Map<LocalDate, Set<String>> namesByDate = new TreeMap<>();
        for (Session s : sessions) {
            int dur = s.getDurationMin() == null ? 0 : s.getDurationMin();
            int c = caloriesOf(weightKg, dur, minutesMap.getOrDefault(s.getId(), new int[3]));
            LocalDate d = s.getStartedAt().toLocalDate();
            calByDate.merge(d, c, Integer::sum);
            minByDate.merge(d, dur, Integer::sum);

            String name = s.getNote();
            if (name != null) {
                name = name.trim();
            }
            if (name == null || name.isBlank()) {
                name = s.getPlanDayId() == null ? null : planDayNameById.get(s.getPlanDayId());
            }
            if (name == null || name.isBlank()) {
                name = firstExerciseBySession.get(s.getId());
            }
            if (name == null || name.isBlank()) {
                name = "训练";
            }
            namesByDate.computeIfAbsent(d, k -> new LinkedHashSet<>()).add(name);
        }
        return calByDate.entrySet().stream()
                .map(e -> {
                    DailyCaloriesVO vo = new DailyCaloriesVO();
                    vo.setDate(e.getKey());
                    vo.setCalories(e.getValue());
                    vo.setDurationMin(minByDate.getOrDefault(e.getKey(), 0));
                    vo.setTrainingNames(new ArrayList<>(namesByDate.getOrDefault(e.getKey(), Set.of())));
                    return vo;
                })
                .toList();
    }

    /** 某动作 1RM 曲线（Epley: w*(1+r/30)，按日取最大） */
    public List<OneRmVO> oneRmTrend(Long exerciseId, int days) {
        Long userId = UserContext.getUserId();
        LocalDate start = LocalDate.now().minusDays(days - 1L);
        List<Session> sessions = sessionMapper.selectList(new LambdaQueryWrapper<Session>()
                .eq(Session::getUserId, userId)
                .eq(Session::getStatus, 2)
                .ge(Session::getStartedAt, start.atStartOfDay()));
        if (sessions.isEmpty()) {
            return List.of();
        }
        List<Long> sessionIds = sessions.stream().map(Session::getId).toList();
        List<SessionSet> sets = sessionSetMapper.selectList(new LambdaQueryWrapper<SessionSet>()
                .in(SessionSet::getSessionId, sessionIds)
                .eq(SessionSet::getExerciseId, exerciseId));
        if (sets.isEmpty()) {
            return List.of();
        }
        Map<Long, LocalDate> dateBySession = sessions.stream()
                .collect(Collectors.toMap(Session::getId, s -> s.getStartedAt().toLocalDate()));

        Map<LocalDate, BigDecimal> bestByDate = new HashMap<>();
        for (SessionSet s : sets) {
            if (s.getWeightKg() == null || s.getReps() == null || s.getReps() <= 0) {
                continue;
            }
            BigDecimal oneRm = s.getWeightKg()
                    .multiply(BigDecimal.ONE.add(BigDecimal.valueOf(s.getReps()).divide(BigDecimal.valueOf(30), 4, RoundingMode.HALF_UP)))
                    .setScale(1, RoundingMode.HALF_UP);
            LocalDate date = dateBySession.get(s.getSessionId());
            bestByDate.merge(date, oneRm, BigDecimal::max);
        }
        return bestByDate.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> {
                    OneRmVO vo = new OneRmVO();
                    vo.setDate(e.getKey());
                    vo.setOneRm(e.getValue());
                    return vo;
                })
                .toList();
    }

    private List<SessionSet> loadSets(List<Session> sessions) {
        if (sessions.isEmpty()) {
            return List.of();
        }
        List<Long> ids = sessions.stream().map(Session::getId).toList();
        return sessionSetMapper.selectList(new LambdaQueryWrapper<SessionSet>()
                .in(SessionSet::getSessionId, ids));
    }

    /**
     * 各训练三类时长(分钟)：[力量, 有氧, 拉伸]
     * 归类规则：trackingType=stretch → 拉伸；有 durationSec/distanceKm 且未标记非 cardio → 有氧；其余 → 力量
     */
    private Map<Long, int[]> minutesByTypeBySession(List<SessionSet> sets) {
        Map<Long, int[]> secondsBySession = new HashMap<>();
        for (SessionSet s : sets) {
            int[] types = secondsBySession.computeIfAbsent(s.getSessionId(), k -> new int[3]);
            int sec = s.getDurationSec() == null ? 0 : s.getDurationSec();
            String type = s.getTrackingTypeSnapshot();
            if ("stretch".equals(type)) {
                types[2] += sec;
            } else if ((s.getDurationSec() != null || s.getDistanceKm() != null)
                    && !"strength".equals(type)) {
                types[1] += sec;
            } else {
                types[0] += sec;
            }
        }
        Map<Long, int[]> minutesBySession = new HashMap<>();
        secondsBySession.forEach((sessionId, seconds) -> minutesBySession.put(
                sessionId, new int[]{seconds[0] / 60, seconds[1] / 60, seconds[2] / 60}));
        return minutesBySession;
    }

    /** 单场热量(kcal)：组级时长不足总时长时，差额按力量训练补齐 */
    private int caloriesOf(BigDecimal weightKg, int totalMinutes, int[] types) {
        int strength = types[0];
        int cardio = types[1];
        int stretch = types[2];
        int rest = Math.max(0, totalMinutes - strength - cardio - stretch);
        return caloriesCalculator.calc(weightKg, strength + rest, cardio, stretch);
    }

    private BigDecimal totalVolume(List<SessionSet> sets) {
        return sets.stream()
                .filter(s -> s.getWeightKg() != null && s.getReps() != null)
                .map(s -> s.getWeightKg().multiply(BigDecimal.valueOf(s.getReps())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
