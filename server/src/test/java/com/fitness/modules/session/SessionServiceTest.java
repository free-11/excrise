package com.fitness.modules.session;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.fitness.common.BusinessException;
import com.fitness.common.CaloriesCalculator;
import com.fitness.common.PageResult;
import com.fitness.modules.exercise.entity.Exercise;
import com.fitness.modules.exercise.mapper.ExerciseMapper;
import com.fitness.modules.session.dto.AddSetRequest;
import com.fitness.modules.session.dto.StartSessionRequest;
import com.fitness.modules.session.dto.UpdateSetRequest;
import com.fitness.modules.session.entity.Session;
import com.fitness.modules.session.entity.SessionSet;
import com.fitness.modules.session.mapper.SessionMapper;
import com.fitness.modules.session.mapper.SessionSetMapper;
import com.fitness.modules.session.vo.SessionDetailVO;
import com.fitness.modules.plan.PlanService;
import com.fitness.security.UserContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionServiceTest {

    @Mock
    private SessionMapper sessionMapper;
    @Mock
    private SessionSetMapper sessionSetMapper;
    @Mock
    private ExerciseMapper exerciseMapper;
    @Mock
    private CaloriesCalculator caloriesCalculator;
    @Mock
    private PlanService planService;

    private SessionService service;

    @BeforeEach
    void setUp() {
        service = new SessionService(sessionMapper, sessionSetMapper, exerciseMapper, caloriesCalculator, planService);
        UserContext.set(1L);
        lenient().when(sessionSetMapper.selectCount(any(Wrapper.class))).thenReturn(1L);
        Exercise bench = new Exercise();
        bench.setId(9L);
        bench.setName("杠铃卧推");
        bench.setIsCustom(0);
        lenient().when(exerciseMapper.selectById(9L)).thenReturn(bench);
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    void start_无进行中训练时创建新会话() {
        when(sessionMapper.selectOne(any(Wrapper.class))).thenReturn(null);
        when(sessionMapper.insert(any(Session.class))).thenAnswer(inv -> {
            inv.getArgument(0, Session.class).setId(10L);
            return 1;
        });

        Session s = service.start(new StartSessionRequest());

        assertNotNull(s.getId());
        assertEquals(1L, s.getUserId());
        assertEquals(1, s.getStatus());
        assertNotNull(s.getStartedAt());
        verify(sessionMapper).insert(any(Session.class));
    }

    @Test
    void start_已有进行中训练直接返回_不重复创建() {
        Session ongoing = new Session();
        ongoing.setId(5L);
        ongoing.setUserId(1L);
        ongoing.setStatus(1);
        when(sessionMapper.selectOne(any(Wrapper.class))).thenReturn(ongoing);

        Session s = service.start(new StartSessionRequest());

        assertEquals(5L, s.getId());
        verify(sessionMapper, never()).insert(any(Session.class));
    }

    @Test
    void addSet_组号按动作递增() {
        Session ongoing = session(1L, 1);
        when(sessionMapper.selectById(1L)).thenReturn(ongoing);
        SessionSet previous = set(99L, 9L, 50, 10);
        previous.setSetNo(2);
        when(sessionSetMapper.selectOne(any(Wrapper.class))).thenReturn(previous);
        when(sessionSetMapper.insert(any(SessionSet.class))).thenAnswer(inv -> {
            inv.getArgument(0, SessionSet.class).setId(100L);
            return 1;
        });

        AddSetRequest req = new AddSetRequest();
        req.setExerciseId(9L);
        req.setWeightKg(BigDecimal.valueOf(60));
        req.setReps(10);

        SessionSet set = service.addSet(1L, req);

        assertEquals(100L, set.getId());
        assertEquals(3, set.getSetNo());
        assertEquals(BigDecimal.valueOf(60), set.getWeightKg());
        assertEquals(10, set.getReps());
        assertEquals("杠铃卧推", set.getExerciseNameSnapshot());
    }

    @Test
    void addSet_客户端重试返回已有记录而不重复插入() {
        Session ongoing = session(1L, 1);
        when(sessionMapper.selectById(1L)).thenReturn(ongoing);
        SessionSet existing = set(88L, 9L, 60, 10);
        existing.setClientId("client-1");
        when(sessionSetMapper.selectOne(any(Wrapper.class))).thenReturn(existing);

        AddSetRequest req = new AddSetRequest();
        req.setExerciseId(9L);
        req.setClientId("client-1");
        req.setWeightKg(BigDecimal.valueOf(60));
        req.setReps(10);

        SessionSet result = service.addSet(1L, req);

        assertSame(existing, result);
        verify(sessionSetMapper, never()).insert(any(SessionSet.class));
    }

    @Test
    void addSet_负数训练数据拒绝() {
        Session ongoing = session(1L, 1);
        when(sessionMapper.selectById(1L)).thenReturn(ongoing);
        AddSetRequest req = new AddSetRequest();
        req.setExerciseId(9L);
        req.setWeightKg(BigDecimal.valueOf(-1));
        req.setReps(10);

        assertThrows(BusinessException.class, () -> service.addSet(1L, req));
        verify(sessionSetMapper, never()).insert(any(SessionSet.class));
    }

    @Test
    void addSet_他人自定义动作拒绝() {
        Session ongoing = session(1L, 1);
        when(sessionMapper.selectById(1L)).thenReturn(ongoing);
        Exercise privateExercise = new Exercise();
        privateExercise.setId(99L);
        privateExercise.setIsCustom(1);
        privateExercise.setUserId(99L);
        when(exerciseMapper.selectById(99L)).thenReturn(privateExercise);
        AddSetRequest req = new AddSetRequest();
        req.setExerciseId(99L);
        req.setReps(10);

        assertThrows(BusinessException.class, () -> service.addSet(1L, req));
        verify(sessionSetMapper, never()).insert(any(SessionSet.class));
    }

    @Test
    void addSet_训练已结束则拒绝() {
        Session done = session(1L, 2);
        when(sessionMapper.selectById(1L)).thenReturn(done);

        AddSetRequest req = new AddSetRequest();
        req.setExerciseId(9L);
        req.setWeightKg(BigDecimal.valueOf(60));
        req.setReps(10);

        assertThrows(BusinessException.class, () -> service.addSet(1L, req));
    }

    @Test
    void addSet_他人训练拒绝() {
        Session other = session(1L, 1);
        other.setUserId(99L);
        when(sessionMapper.selectById(1L)).thenReturn(other);

        AddSetRequest req = new AddSetRequest();
        req.setExerciseId(9L);
        req.setWeightKg(BigDecimal.valueOf(60));
        req.setReps(10);

        assertThrows(BusinessException.class, () -> service.addSet(1L, req));
    }

    @Test
    void finish_计算时长并置为完成() {
        Session ongoing = session(1L, 1);
        ongoing.setStartedAt(LocalDateTime.now().minusMinutes(65));
        when(sessionMapper.selectById(1L)).thenReturn(ongoing);
        when(sessionMapper.updateById(any(Session.class))).thenReturn(1);

        Session done = service.finish(1L);

        assertEquals(2, done.getStatus());
        assertTrue(done.getDurationMin() >= 64 && done.getDurationMin() <= 66);
        assertNotNull(done.getEndedAt());
    }

    @Test
    void finish_不足1分钟按1分钟计算() {
        Session ongoing = session(1L, 1);
        ongoing.setStartedAt(LocalDateTime.now().minusSeconds(40));
        when(sessionMapper.selectById(1L)).thenReturn(ongoing);
        when(sessionMapper.updateById(any(Session.class))).thenReturn(1);

        Session done = service.finish(1L);

        assertEquals(1, done.getDurationMin());
    }

    @Test
    void finish_秒级训练按0分钟计算() {
        Session ongoing = session(1L, 1);
        ongoing.setStartedAt(LocalDateTime.now().minusSeconds(5));
        when(sessionMapper.selectById(1L)).thenReturn(ongoing);
        when(sessionMapper.updateById(any(Session.class))).thenReturn(1);

        Session done = service.finish(1L);

        assertEquals(0, done.getDurationMin());
    }

    @Test
    void delete_删除会话及其组记录() {
        Session s = session(1L, 2);
        when(sessionMapper.selectById(1L)).thenReturn(s);

        service.delete(1L);

        verify(sessionMapper).deleteById(1L);
        verify(sessionSetMapper).delete(any(Wrapper.class));
    }

    @Test
    void detail_汇总容量动作数与组数() {
        Session s = session(1L, 2);
        when(sessionMapper.selectById(1L)).thenReturn(s);
        when(sessionSetMapper.selectList(any(Wrapper.class))).thenReturn(List.of(
                set(1L, 9L, 60, 10),
                set(2L, 9L, 70, 5),
                set(3L, 12L, 40, 12)
        ));
        Exercise bench = new Exercise();
        bench.setId(9L);
        bench.setName("杠铃卧推");
        Exercise squat = new Exercise();
        squat.setId(12L);
        squat.setName("深蹲");
        when(exerciseMapper.selectBatchIdsIncludingDeleted(anyCollection())).thenReturn(List.of(bench, squat));

        SessionDetailVO vo = service.detail(1L);

        assertEquals(3, vo.getTotalSets());
        assertEquals(2, vo.getExerciseCount());
        assertEquals(BigDecimal.valueOf(60 * 10 + 70 * 5 + 40 * 12), vo.getTotalVolume());
        assertEquals("杠铃卧推", vo.getSets().get(0).getExerciseName());
        assertEquals("深蹲", vo.getSets().get(2).getExerciseName());
    }

    @Test
    void detail_优先使用训练时的部位快照而不是动作库当前值() {
        Session s = session(1L, 2);
        when(sessionMapper.selectById(1L)).thenReturn(s);

        SessionSet recordedSet = set(1L, 9L, 60, 10);
        recordedSet.setExerciseNameSnapshot("杠铃卧推");
        recordedSet.setMuscleGroupSnapshot("胸");
        recordedSet.setMuscleSecondarySnapshot("肩,臂");
        when(sessionSetMapper.selectList(any(Wrapper.class))).thenReturn(List.of(recordedSet));

        Exercise editedExercise = new Exercise();
        editedExercise.setId(9L);
        editedExercise.setName("已改名动作");
        editedExercise.setMuscleGroup("背");
        editedExercise.setMuscleSecondary("核心");
        when(exerciseMapper.selectBatchIdsIncludingDeleted(anyCollection())).thenReturn(List.of(editedExercise));

        SessionDetailVO vo = service.detail(1L);

        assertEquals(List.of("胸"), vo.getPrimaryMuscles());
        assertEquals(List.of("肩", "臂"), vo.getSecondaryMuscles());
        assertEquals("杠铃卧推", vo.getSets().get(0).getExerciseName());
        assertEquals("胸", vo.getSets().get(0).getMuscleGroup());
        assertEquals("肩,臂", vo.getSets().get(0).getMuscleSecondary());
    }

    @Test
    void detail_返回每个部位的主练和辅助组数并支持中文分隔符() {
        Session s = session(1L, 2);
        when(sessionMapper.selectById(1L)).thenReturn(s);

        SessionSet chest = set(1L, 9L, 60, 10);
        chest.setMuscleGroupSnapshot("胸");
        chest.setMuscleSecondarySnapshot("肩，臂");
        SessionSet legs = set(2L, 12L, 80, 8);
        legs.setMuscleGroupSnapshot("腿");
        legs.setMuscleSecondarySnapshot("臀,核心");
        when(sessionSetMapper.selectList(any(Wrapper.class))).thenReturn(List.of(chest, legs));
        when(exerciseMapper.selectBatchIdsIncludingDeleted(anyCollection())).thenReturn(List.of());

        SessionDetailVO vo = service.detail(1L);

        assertEquals(List.of("胸", "腿"), vo.getPrimaryMuscles());
        assertEquals(List.of("肩", "臂", "臀", "核心"), vo.getSecondaryMuscles());
        assertEquals(6, vo.getMuscleStats().size());
        assertEquals(List.of("胸", "肩", "臂", "腿", "臀", "核心"),
                vo.getMuscleStats().stream().map(stat -> stat.getName()).toList());
        assertEquals("胸", vo.getMuscleStats().get(0).getName());
        assertEquals(1, vo.getMuscleStats().get(0).getPrimarySets());
        assertEquals(0, vo.getMuscleStats().get(0).getSecondarySets());
        assertEquals("肩", vo.getMuscleStats().get(1).getName());
        assertEquals(0, vo.getMuscleStats().get(1).getPrimarySets());
        assertEquals(1, vo.getMuscleStats().get(1).getSecondarySets());
        assertEquals("腿", vo.getMuscleStats().get(3).getName());
    }

    @Test
    void detail_同一动作的主部位不会重复计为辅助部位() {
        Session s = session(1L, 2);
        when(sessionMapper.selectById(1L)).thenReturn(s);
        SessionSet set = set(1L, 9L, 60, 10);
        set.setMuscleGroupSnapshot("胸");
        set.setMuscleSecondarySnapshot("胸,肩");
        when(sessionSetMapper.selectList(any(Wrapper.class))).thenReturn(List.of(set));
        when(exerciseMapper.selectBatchIdsIncludingDeleted(anyCollection())).thenReturn(List.of());

        SessionDetailVO vo = service.detail(1L);

        assertEquals(List.of("胸"), vo.getPrimaryMuscles());
        assertEquals(List.of("肩"), vo.getSecondaryMuscles());
        assertEquals(1, vo.getMuscleStats().get(0).getPrimarySets());
        assertEquals(0, vo.getMuscleStats().get(0).getSecondarySets());
        assertEquals("肩", vo.getMuscleStats().get(1).getName());
    }

    @Test
    void history_仅返回已完成训练() {
        Session s = session(1L, 2);
        when(sessionMapper.selectPage(any(), any(Wrapper.class))).thenAnswer(inv -> {
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<Session> page = inv.getArgument(0);
            page.setRecords(List.of(s));
            page.setTotal(1);
            return page;
        });
        when(sessionSetMapper.selectList(any(Wrapper.class))).thenReturn(List.of());

        PageResult<SessionDetailVO> page = service.history(0, 10);

        assertEquals(1, page.getTotal());
        assertEquals(1, page.getRecords().size());
        assertEquals(2, page.getRecords().get(0).getStatus());
    }

    @Test
    void addSet_cardio_accepts_duration_and_rejects_strength_metrics() {
        Session ongoing = session(1L, 1);
        when(sessionMapper.selectById(1L)).thenReturn(ongoing);
        Exercise swim = new Exercise();
        swim.setId(20L);
        swim.setName("游泳");
        swim.setCategory("有氧");
        swim.setIsCustom(0);
        when(exerciseMapper.selectById(20L)).thenReturn(swim);

        AddSetRequest invalid = new AddSetRequest();
        invalid.setExerciseId(20L);
        invalid.setWeightKg(BigDecimal.TEN);
        invalid.setReps(10);
        assertThrows(BusinessException.class, () -> service.addSet(1L, invalid));

        AddSetRequest valid = new AddSetRequest();
        valid.setExerciseId(20L);
        valid.setDurationSec(1800);
        valid.setDistanceKm(BigDecimal.valueOf(1.5));
        when(sessionSetMapper.insert(any(SessionSet.class))).thenAnswer(inv -> {
            inv.getArgument(0, SessionSet.class).setId(101L);
            return 1;
        });
        SessionSet saved = service.addSet(1L, valid);
        assertEquals("cardio", saved.getTrackingTypeSnapshot());
        assertEquals(1800, saved.getDurationSec());
    }

    @Test
    void addSet_duration_rejects_metrics_not_shown_by_its_input_profile() {
        Session ongoing = session(1L, 1);
        when(sessionMapper.selectById(1L)).thenReturn(ongoing);
        Exercise incline = new Exercise();
        incline.setId(21L);
        incline.setName("跑步机爬坡");
        incline.setCategory("有氧");
        incline.setTrackingType("duration");
        incline.setIsCustom(0);
        when(exerciseMapper.selectById(21L)).thenReturn(incline);

        AddSetRequest invalid = new AddSetRequest();
        invalid.setExerciseId(21L);
        invalid.setDurationSec(1200);
        invalid.setRpe(BigDecimal.valueOf(8));

        assertThrows(BusinessException.class, () -> service.addSet(1L, invalid));
        verify(sessionSetMapper, never()).insert(any(SessionSet.class));
    }

    @Test
    void addSet_profile_specific_values_must_be_positive_and_stretch_uses_duration_only() {
        Session ongoing = session(1L, 1);
        when(sessionMapper.selectById(1L)).thenReturn(ongoing);
        when(exerciseMapper.selectById(22L)).thenReturn(trackingExercise(22L, "健腹轮", "reps"));
        when(exerciseMapper.selectById(23L)).thenReturn(trackingExercise(23L, "跑步机爬坡", "duration"));
        when(exerciseMapper.selectById(24L)).thenReturn(trackingExercise(24L, "儿童式拉伸", "stretch"));

        AddSetRequest zeroReps = new AddSetRequest();
        zeroReps.setExerciseId(22L);
        zeroReps.setReps(0);
        AddSetRequest zeroDuration = new AddSetRequest();
        zeroDuration.setExerciseId(23L);
        zeroDuration.setDurationSec(0);
        AddSetRequest stretchReps = new AddSetRequest();
        stretchReps.setExerciseId(24L);
        stretchReps.setReps(10);

        assertThrows(BusinessException.class, () -> service.addSet(1L, zeroReps));
        assertThrows(BusinessException.class, () -> service.addSet(1L, zeroDuration));
        assertThrows(BusinessException.class, () -> service.addSet(1L, stretchReps));
        verify(sessionSetMapper, never()).insert(any(SessionSet.class));
    }

    @Test
    void detail_does_not_count_stretch_duration_as_cardio() {
        Session done = session(1L, 2);
        done.setDurationMin(60);
        when(sessionMapper.selectById(1L)).thenReturn(done);
        SessionSet stretch = set(1L, 30L, 0, 1);
        stretch.setWeightKg(null);
        stretch.setReps(null);
        stretch.setDurationSec(600);
        stretch.setTrackingTypeSnapshot("stretch");
        SessionSet cardio = set(2L, 31L, 0, 1);
        cardio.setWeightKg(null);
        cardio.setReps(null);
        cardio.setDurationSec(600);
        cardio.setTrackingTypeSnapshot("cardio");
        when(sessionSetMapper.selectList(any(Wrapper.class))).thenReturn(List.of(stretch, cardio));
        when(exerciseMapper.selectBatchIdsIncludingDeleted(anyCollection())).thenReturn(List.of());

        service.detail(1L);

        verify(caloriesCalculator).calc(any(), eq(60), eq(10));
    }

    @Test
    void deleteSet_删除后同一动作组号保持连续() {
        Session ongoing = session(1L, 1);
        when(sessionMapper.selectById(1L)).thenReturn(ongoing);
        SessionSet deleted = set(2L, 9L, 60, 10);
        deleted.setSetNo(2);
        deleted.setGroupType("training");
        SessionSet remaining = set(3L, 9L, 70, 8);
        remaining.setSetNo(3);
        remaining.setGroupType("training");
        when(sessionSetMapper.selectById(2L)).thenReturn(deleted);
        when(sessionSetMapper.selectList(any(Wrapper.class))).thenReturn(List.of(remaining));

        service.deleteSet(1L, 2L);

        verify(sessionSetMapper).updateById(argThat((SessionSet updated) -> updated.getId() == 3L
                && updated.getSetNo() == 1));
    }

    @Test
    void updateSet_修改后保留动作类型校验并更新数据() {
        Session ongoing = session(1L, 1);
        when(sessionMapper.selectById(1L)).thenReturn(ongoing);
        SessionSet existing = set(2L, 9L, 60, 10);
        when(sessionSetMapper.selectById(2L)).thenReturn(existing);
        when(sessionSetMapper.updateById(any(SessionSet.class))).thenReturn(1);

        UpdateSetRequest req = new UpdateSetRequest();
        req.setWeightKg(BigDecimal.valueOf(75));
        req.setReps(8);

        SessionSet updated = service.updateSet(1L, 2L, req);

        assertEquals(BigDecimal.valueOf(75), updated.getWeightKg());
        assertEquals(8, updated.getReps());
        verify(sessionSetMapper).updateById(existing);
    }

    private Session session(Long id, int status) {
        Session s = new Session();
        s.setId(id);
        s.setUserId(1L);
        s.setStatus(status);
        s.setStartedAt(LocalDateTime.now());
        return s;
    }

    private SessionSet set(Long id, Long exerciseId, int weight, int reps) {
        SessionSet set = new SessionSet();
        set.setId(id);
        set.setSessionId(1L);
        set.setExerciseId(exerciseId);
        set.setSetNo(1);
        set.setWeightKg(BigDecimal.valueOf(weight));
        set.setReps(reps);
        return set;
    }

    private Exercise trackingExercise(Long id, String name, String trackingType) {
        Exercise exercise = new Exercise();
        exercise.setId(id);
        exercise.setName(name);
        exercise.setCategory("力量");
        exercise.setTrackingType(trackingType);
        exercise.setIsCustom(0);
        return exercise;
    }
}
