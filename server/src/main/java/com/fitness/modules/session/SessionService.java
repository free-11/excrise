package com.fitness.modules.session;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitness.common.BusinessException;
import com.fitness.common.CaloriesCalculator;
import com.fitness.common.PageResult;
import com.fitness.modules.exercise.mapper.ExerciseMapper;
import com.fitness.modules.exercise.entity.Exercise;
import com.fitness.modules.exercise.ExerciseService;
import com.fitness.modules.session.dto.AddSetRequest;
import com.fitness.modules.session.dto.StartSessionRequest;
import com.fitness.modules.session.dto.UpdateSetRequest;
import com.fitness.modules.session.entity.Session;
import com.fitness.modules.session.entity.SessionSet;
import com.fitness.modules.session.mapper.SessionMapper;
import com.fitness.modules.session.mapper.SessionSetMapper;
import com.fitness.modules.session.vo.SessionDetailVO;
import com.fitness.modules.session.vo.SessionMuscleStatVO;
import com.fitness.modules.session.vo.SessionSetVO;
import com.fitness.modules.plan.PlanService;
import com.fitness.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DuplicateKeyException;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class SessionService {

    private final SessionMapper sessionMapper;
    private final SessionSetMapper sessionSetMapper;
    private final ExerciseMapper exerciseMapper;
    private final CaloriesCalculator caloriesCalculator;
    private final PlanService planService;

    /** 开始训练：已有进行中会话则直接返回 */
    @Transactional
    public synchronized Session start(StartSessionRequest req) {
        Long userId = UserContext.getUserId();
        Session ongoing = getOngoing(userId);
        if (ongoing != null) {
            return ongoing;
        }
        Session session = new Session();
        session.setUserId(userId);
        session.setStartedAt(LocalDateTime.now());
        session.setStatus(1);
        if (req != null) {
            session.setNote(req.getNote());
        }
        PlanService.SessionPlan plan = planService.resolveSessionPlan(
                userId, req == null ? null : req.getPlanId(), req == null ? null : req.getPlanDayId());
        if (plan != null) {
            session.setPlanId(plan.planId());
            session.setPlanDayId(plan.planDayId());
        }
        sessionMapper.insert(session);
        return session;
    }

    /** 当前进行中的训练（无则返回 null） */
    public SessionDetailVO current() {
        Long userId = UserContext.getUserId();
        Session session = getOngoing(userId);
        return session == null ? null : buildDetail(session);
    }

    /** 追加一组 */
    @Transactional
    public synchronized SessionSet addSet(Long sessionId, AddSetRequest req) {
        Long userId = UserContext.getUserId();
        Session session = mustOwn(sessionId, userId);
        if (session.getStatus() != 1) {
            throw new BusinessException("训练已结束，无法追加组记录");
        }
        if (req.getClientId() != null && !req.getClientId().isBlank()) {
            SessionSet existing = sessionSetMapper.selectOne(new LambdaQueryWrapper<SessionSet>()
                    .eq(SessionSet::getSessionId, sessionId)
                    .eq(SessionSet::getClientId, req.getClientId())
                    .last("LIMIT 1"));
            if (existing != null) return existing;
        }
        Exercise exercise = exerciseMapper.selectById(req.getExerciseId());
        if (exercise == null
                || (exercise.getIsCustom() == 1 && !UserContext.getUserId().equals(exercise.getUserId()))) {
            throw new BusinessException(404, "动作不存在");
        }
        String trackingType = ExerciseService.normalizeTrackingType(exercise.getTrackingType(), exercise.getCategory());
        validateSet(req, trackingType);
        String groupType = req.getGroupType();
        if (groupType == null || groupType.isBlank()) {
            groupType = "training";
        }
        if (!"warmup".equals(groupType) && !"training".equals(groupType) && !"stretch".equals(groupType)) {
            throw new BusinessException("分组类型不合法");
        }
        SessionSet lastSet = sessionSetMapper.selectOne(new LambdaQueryWrapper<SessionSet>()
                .eq(SessionSet::getSessionId, sessionId)
                .eq(SessionSet::getExerciseId, req.getExerciseId())
                .eq(SessionSet::getGroupType, groupType)
                .orderByDesc(SessionSet::getSetNo)
                .last("LIMIT 1"));
        SessionSet set = new SessionSet();
        set.setSessionId(sessionId);
        set.setExerciseId(req.getExerciseId());
        set.setClientId(req.getClientId());
        set.setExerciseNameSnapshot(exercise.getName());
        set.setMuscleGroupSnapshot(exercise.getMuscleGroup());
        set.setMuscleSecondarySnapshot(exercise.getMuscleSecondary());
        set.setTrackingTypeSnapshot(trackingType);
        set.setGroupType(groupType);
        set.setSetNo(lastSet == null || lastSet.getSetNo() == null ? 1 : lastSet.getSetNo() + 1);
        set.setWeightKg(req.getWeightKg());
        set.setReps(req.getReps());
        set.setRpe(req.getRpe());
        set.setDurationSec(req.getDurationSec());
        set.setDistanceKm(req.getDistanceKm());
        set.setNote(req.getNote());
        try {
            sessionSetMapper.insert(set);
        } catch (DuplicateKeyException duplicate) {
            // The unique key closes the check-then-insert race for offline retries.
            if (req.getClientId() == null || req.getClientId().isBlank()) {
                throw duplicate;
            }
            SessionSet existing = sessionSetMapper.selectOne(new LambdaQueryWrapper<SessionSet>()
                    .eq(SessionSet::getSessionId, sessionId)
                    .eq(SessionSet::getClientId, req.getClientId())
                    .last("LIMIT 1"));
            if (existing == null) throw duplicate;
            return existing;
        }
        return set;
    }

    /** 删除一组记录 */
    @Transactional
    public void deleteSet(Long sessionId, Long setId) {
        Long userId = UserContext.getUserId();
        Session session = mustOwn(sessionId, userId);
        if (!Integer.valueOf(1).equals(session.getStatus())) {
            throw new BusinessException("训练已结束，无法删除组记录");
        }
        SessionSet set = sessionSetMapper.selectById(setId);
        if (set == null || !set.getSessionId().equals(sessionId)) {
            throw new BusinessException(404, "组记录不存在");
        }
        sessionSetMapper.deleteById(setId);
        renumberSets(sessionId, set.getExerciseId(), set.getGroupType());
    }

    private void renumberSets(Long sessionId, Long exerciseId, String groupType) {
        List<SessionSet> remaining = sessionSetMapper.selectList(new LambdaQueryWrapper<SessionSet>()
                .eq(SessionSet::getSessionId, sessionId)
                .eq(SessionSet::getExerciseId, exerciseId)
                .eq(SessionSet::getGroupType, groupType)
                .orderByAsc(SessionSet::getId));
        for (int index = 0; index < remaining.size(); index++) {
            SessionSet remainingSet = remaining.get(index);
            int expectedSetNo = index + 1;
            if (!Integer.valueOf(expectedSetNo).equals(remainingSet.getSetNo())) {
                remainingSet.setSetNo(expectedSetNo);
                sessionSetMapper.updateById(remainingSet);
            }
        }
    }

    /** Update one set while the workout is in progress. */
    @Transactional
    public SessionSet updateSet(Long sessionId, Long setId, UpdateSetRequest req) {
        Long userId = UserContext.getUserId();
        Session session = mustOwn(sessionId, userId);
        if (!Integer.valueOf(1).equals(session.getStatus())) {
            throw new BusinessException("训练已结束，无法调整组记录");
        }
        SessionSet set = sessionSetMapper.selectById(setId);
        if (set == null || !sessionId.equals(set.getSessionId())) {
            throw new BusinessException(404, "组记录不存在");
        }
        Exercise exercise = exerciseMapper.selectById(set.getExerciseId());
        if (exercise == null
                || (exercise.getIsCustom() == 1 && !userId.equals(exercise.getUserId()))) {
            throw new BusinessException(404, "动作不存在");
        }
        AddSetRequest validation = new AddSetRequest();
        validation.setExerciseId(set.getExerciseId());
        validation.setWeightKg(req.getWeightKg());
        validation.setReps(req.getReps());
        validation.setRpe(req.getRpe());
        validation.setDurationSec(req.getDurationSec());
        validation.setDistanceKm(req.getDistanceKm());
        String trackingType = ExerciseService.normalizeTrackingType(
                exercise.getTrackingType(), exercise.getCategory());
        validateSet(validation, trackingType);

        set.setWeightKg(req.getWeightKg());
        set.setReps(req.getReps());
        set.setRpe(req.getRpe());
        set.setDurationSec(req.getDurationSec());
        set.setDistanceKm(req.getDistanceKm());
        set.setNote(req.getNote());
        sessionSetMapper.updateById(set);
        return set;
    }

    /** 结束训练 */
    @Transactional
    public Session finish(Long sessionId) {
        Long userId = UserContext.getUserId();
        Session session = mustOwn(sessionId, userId);
        if (session.getStatus() == 2) {
            return session;
        }
        Long setCount = sessionSetMapper.selectCount(new LambdaQueryWrapper<SessionSet>()
                .eq(SessionSet::getSessionId, sessionId));
        if (setCount == null || setCount == 0) {
            throw new BusinessException("请至少记录一组训练数据");
        }
        LocalDateTime end = LocalDateTime.now();
        session.setEndedAt(end);
        // 时长四舍五入到分钟：30 秒以上记 1 分钟，避免不足 1 分钟被记 0 导致统计/日历漏记
        long seconds = Duration.between(session.getStartedAt(), end).getSeconds();
        session.setDurationMin((int) (Math.max(0, seconds + 30) / 60));
        session.setStatus(2);
        sessionMapper.updateById(session);
        planService.advanceAfterSession(userId, session.getPlanId(), session.getPlanDayId());
        return session;
    }

    /** 删除训练（含组记录） */
    @Transactional
    public void delete(Long sessionId) {
        Long userId = UserContext.getUserId();
        mustOwn(sessionId, userId);
        sessionMapper.deleteById(sessionId);
        sessionSetMapper.delete(new LambdaQueryWrapper<SessionSet>()
                .eq(SessionSet::getSessionId, sessionId));
    }

    /** 训练详情 */
    public SessionDetailVO detail(Long sessionId) {
        Long userId = UserContext.getUserId();
        Session session = mustOwn(sessionId, userId);
        return buildDetail(session);
    }

    public Session requireOwnedCompleted(Long sessionId, Long userId) {
        Session session = mustOwn(sessionId, userId);
        if (!Integer.valueOf(2).equals(session.getStatus())) {
            throw new BusinessException("训练完成后才能分享");
        }
        return session;
    }

    public SessionDetailVO sharedDetail(Long sessionId) {
        Session session = sessionMapper.selectById(sessionId);
        if (session == null || !Integer.valueOf(2).equals(session.getStatus())) {
            throw new BusinessException(404, "训练记录不存在");
        }
        return buildDetail(session);
    }

    /** 某天的已完成训练（按开始时间正序），用于日历点击查看 */
    public List<SessionDetailVO> listByDate(LocalDate date) {
        Long userId = UserContext.getUserId();
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();
        List<Session> sessions = sessionMapper.selectList(new LambdaQueryWrapper<Session>()
                .eq(Session::getUserId, userId)
                .eq(Session::getStatus, 2)
                .ge(Session::getStartedAt, start)
                .lt(Session::getStartedAt, end)
                .orderByAsc(Session::getStartedAt));
        return buildDetails(sessions);
    }

    /** 历史列表（分页，只含已完成） */
    public PageResult<SessionDetailVO> history(long page, long size) {
        Long userId = UserContext.getUserId();
        Page<Session> p = sessionMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Session>()
                        .eq(Session::getUserId, userId)
                        .eq(Session::getStatus, 2)
                        .orderByDesc(Session::getStartedAt));
        List<SessionDetailVO> records = buildDetails(p.getRecords());
        return new PageResult<>(records, p.getTotal(), page, size);
    }

    private Session getOngoing(Long userId) {
        return sessionMapper.selectOne(new LambdaQueryWrapper<Session>()
                .eq(Session::getUserId, userId)
                .eq(Session::getStatus, 1)
                .orderByDesc(Session::getStartedAt)
                .last("LIMIT 1"));
    }

    private Session mustOwn(Long sessionId, Long userId) {
        Session session = sessionMapper.selectById(sessionId);
        if (session == null || !session.getUserId().equals(userId)) {
            throw new BusinessException(404, "训练记录不存在");
        }
        return session;
    }

    private SessionDetailVO buildDetail(Session session) {
        List<SessionSet> sets = sessionSetMapper.selectList(new LambdaQueryWrapper<SessionSet>()
                .eq(SessionSet::getSessionId, session.getId())
                .orderByAsc(SessionSet::getId));
        return buildDetail(session, sets, loadExercises(sets));
    }

    private List<SessionDetailVO> buildDetails(List<Session> sessions) {
        if (sessions.isEmpty()) return List.of();
        List<Long> sessionIds = sessions.stream().map(Session::getId).toList();
        List<SessionSet> sets = sessionSetMapper.selectList(new LambdaQueryWrapper<SessionSet>()
                .in(SessionSet::getSessionId, sessionIds)
                .orderByAsc(SessionSet::getId));
        Map<Long, List<SessionSet>> setsBySession = sets.stream()
                .collect(java.util.stream.Collectors.groupingBy(SessionSet::getSessionId));
        Map<Long, Exercise> exercises = loadExercises(sets);
        return sessions.stream()
                .map(session -> buildDetail(session, setsBySession.getOrDefault(session.getId(), List.of()), exercises))
                .toList();
    }

    private Map<Long, Exercise> loadExercises(List<SessionSet> sets) {
        java.util.Set<Long> ids = sets.stream().map(SessionSet::getExerciseId)
                .filter(java.util.Objects::nonNull).collect(java.util.stream.Collectors.toSet());
        if (ids.isEmpty()) return Map.of();
        List<Exercise> rows = exerciseMapper.selectBatchIdsIncludingDeleted(ids);
        if (rows == null || rows.isEmpty()) return Map.of();
        return rows.stream()
                .collect(java.util.stream.Collectors.toMap(Exercise::getId, e -> e));
    }

    private SessionDetailVO buildDetail(Session session, List<SessionSet> sets, Map<Long, Exercise> exercises) {

        // 动作名称 / 主部位 / 次要部位映射
        Map<Long, String> nameMap = new HashMap<>();
        Map<Long, String> muscleMap = new HashMap<>();
        Map<Long, String> muscleSecMap = new HashMap<>();
        Map<Long, String> trackingMap = new HashMap<>();
        sets.forEach(s -> {
            putSnapshot(nameMap, s.getExerciseId(), s.getExerciseNameSnapshot());
            putSnapshot(muscleMap, s.getExerciseId(), s.getMuscleGroupSnapshot());
            putSnapshot(muscleSecMap, s.getExerciseId(), s.getMuscleSecondarySnapshot());
            putSnapshot(trackingMap, s.getExerciseId(), s.getTrackingTypeSnapshot());
        });
        exercises.values().forEach(e -> {
            nameMap.putIfAbsent(e.getId(), e.getName());
            muscleMap.putIfAbsent(e.getId(), e.getMuscleGroup());
            muscleSecMap.putIfAbsent(e.getId(), e.getMuscleSecondary());
            trackingMap.putIfAbsent(e.getId(), ExerciseService.normalizeTrackingType(e.getTrackingType(), e.getCategory()));
        });

        List<SessionSetVO> setVos = sets.stream().map(s -> {
            SessionSetVO vo = new SessionSetVO();
            vo.setId(s.getId());
            vo.setExerciseId(s.getExerciseId());
            vo.setExerciseName(nameMap.getOrDefault(s.getExerciseId(), ""));
            vo.setTrackingType(ExerciseService.normalizeTrackingType(trackingMap.get(s.getExerciseId()), null));
            vo.setMuscleGroup(muscleMap.getOrDefault(s.getExerciseId(), ""));
            vo.setMuscleSecondary(muscleSecMap.getOrDefault(s.getExerciseId(), ""));
            vo.setSetNo(s.getSetNo());
            vo.setGroupType(s.getGroupType());
            vo.setWeightKg(s.getWeightKg());
            vo.setReps(s.getReps());
            vo.setRpe(s.getRpe());
            vo.setDurationSec(s.getDurationSec());
            vo.setDistanceKm(s.getDistanceKm());
            vo.setNote(s.getNote());
            return vo;
        }).toList();

        SessionDetailVO vo = new SessionDetailVO();
        vo.setId(session.getId());
        vo.setPlanId(session.getPlanId());
        vo.setPlanDayId(session.getPlanDayId());
        vo.setStartedAt(session.getStartedAt());
        vo.setEndedAt(session.getEndedAt());
        vo.setDurationMin(session.getDurationMin());
        vo.setNote(session.getNote());
        vo.setStatus(session.getStatus());
        vo.setSets(setVos);
        vo.setTotalSets(sets.size());
        vo.setExerciseCount((int) sets.stream().map(SessionSet::getExerciseId).distinct().count());
        vo.setTotalVolume(sets.stream()
                .filter(s -> s.getWeightKg() != null && s.getReps() != null)
                .map(s -> s.getWeightKg().multiply(BigDecimal.valueOf(s.getReps())))
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        vo.setCalories(calcCalories(session, sets));
        List<String> primary = sets.stream()
                .flatMap(s -> splitMuscles(muscleMap.get(s.getExerciseId())).stream())
                .distinct()
                .toList();
        List<String> secondary = sets.stream()
                .flatMap(s -> splitMuscles(muscleSecMap.get(s.getExerciseId())).stream())
                .filter(g -> !primary.contains(g))
                .distinct()
                .toList();
        vo.setPrimaryMuscles(primary);
        vo.setSecondaryMuscles(secondary);
        vo.setMuscles(Stream.concat(primary.stream(), secondary.stream()).toList());
        vo.setMuscleStats(buildMuscleStats(sets, muscleMap, muscleSecMap));
        return vo;
    }

    /** 逗号分隔的次要部位 -> 部位列表（过滤空值） */
    private void putSnapshot(Map<Long, String> values, Long exerciseId, String value) {
        if (exerciseId != null && value != null && !value.isBlank()) {
            values.putIfAbsent(exerciseId, value.trim());
        }
    }

    private List<String> splitMuscles(String s) {
        if (s == null || s.isBlank()) {
            return List.of();
        }
        return Arrays.stream(s.split("[,，、/|]"))
                .map(String::trim)
                .filter(g -> !g.isBlank())
                .distinct()
                .toList();
    }

    private List<SessionMuscleStatVO> buildMuscleStats(
            List<SessionSet> sets,
            Map<Long, String> muscleMap,
            Map<Long, String> muscleSecMap) {
        Map<String, int[]> counts = new LinkedHashMap<>();
        sets.forEach(set -> {
            List<String> primaryNames = splitMuscles(muscleMap.get(set.getExerciseId()));
            primaryNames.forEach(name ->
                    counts.computeIfAbsent(name, ignored -> new int[2])[0]++);
            splitMuscles(muscleSecMap.get(set.getExerciseId())).stream()
                    .filter(name -> !primaryNames.contains(name))
                    .forEach(name -> counts.computeIfAbsent(name, ignored -> new int[2])[1]++);
        });
        return counts.entrySet().stream()
                .map(entry -> {
                    int[] count = entry.getValue();
                    return new SessionMuscleStatVO(entry.getKey(), count[0], count[1], count[0] + count[1]);
                })
                .toList();
    }

    /** 估算热量：按有氧组时长(有 durationSec/distanceKm)与其余力量时长分别以不同 MET 计算 */
    private int calcCalories(Session session, List<SessionSet> sets) {
        int totalMin = session.getDurationMin() == null ? 0 : session.getDurationMin();
        int cardioSec = sets.stream()
                .filter(this::isCardioSet)
                .mapToInt(s -> s.getDurationSec() == null ? 0 : s.getDurationSec())
                .sum();
        return caloriesCalculator.calc(
                caloriesCalculator.latestWeightKg(session.getUserId()),
                totalMin,
                cardioSec / 60);
    }

    private boolean isCardioSet(SessionSet set) {
        return (set.getDurationSec() != null || set.getDistanceKm() != null)
                && (set.getTrackingTypeSnapshot() == null || "cardio".equals(set.getTrackingTypeSnapshot()));
    }

    private void validateSet(AddSetRequest req, String trackingType) {
        if (req.getWeightKg() != null && req.getWeightKg().signum() < 0
                || req.getReps() != null && (req.getReps() <= 0 || req.getReps() > 1000)
                || req.getRpe() != null && (req.getRpe().compareTo(BigDecimal.valueOf(6)) < 0
                || req.getRpe().compareTo(BigDecimal.TEN) > 0)
                || req.getDurationSec() != null && (req.getDurationSec() <= 0 || req.getDurationSec() > 86400)
                || req.getDistanceKm() != null && req.getDistanceKm().signum() < 0) {
            throw new BusinessException("训练数据不合法");
        }
        if ("strength".equals(trackingType)) {
            if (req.getDurationSec() != null || req.getDistanceKm() != null
                    || req.getWeightKg() == null || req.getReps() == null) {
                throw new BusinessException("力量动作请填写重量或次数");
            }
        } else if ("reps".equals(trackingType)) {
            if (req.getWeightKg() != null || req.getDurationSec() != null || req.getDistanceKm() != null
                    || req.getRpe() != null
                    || req.getReps() == null) {
                throw new BusinessException("自重动作请填写次数");
            }
        } else if ("duration".equals(trackingType)) {
            if (req.getWeightKg() != null || req.getReps() != null || req.getDistanceKm() != null
                    || req.getRpe() != null
                    || req.getDurationSec() == null) {
                throw new BusinessException("计时动作请填写时长");
            }
        } else if ("cardio".equals(trackingType)) {
            if (req.getWeightKg() != null || req.getReps() != null || req.getRpe() != null
                    || req.getDurationSec() == null || req.getDistanceKm() == null) {
                throw new BusinessException("有氧动作请填写时长或距离");
            }
        } else if ("stretch".equals(trackingType)) {
            if (req.getWeightKg() != null || req.getReps() != null || req.getDistanceKm() != null
                    || req.getRpe() != null || req.getDurationSec() == null) {
                throw new BusinessException("拉伸动作请填写时长");
            }
        } else {
            throw new BusinessException("动作记录类型不合法");
        }
    }
}
