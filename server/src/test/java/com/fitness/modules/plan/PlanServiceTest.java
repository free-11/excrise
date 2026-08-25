package com.fitness.modules.plan;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.fitness.common.BusinessException;
import com.fitness.modules.exercise.entity.Exercise;
import com.fitness.modules.exercise.mapper.ExerciseMapper;
import com.fitness.modules.plan.dto.CreatePlanRequest;
import com.fitness.modules.plan.entity.Plan;
import com.fitness.modules.plan.entity.PlanDay;
import com.fitness.modules.plan.entity.PlanItem;
import com.fitness.modules.plan.mapper.PlanDayMapper;
import com.fitness.modules.plan.mapper.PlanItemMapper;
import com.fitness.modules.plan.mapper.PlanMapper;
import com.fitness.modules.plan.vo.PlanDetailVO;
import com.fitness.security.UserContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlanServiceTest {

    @Mock
    private PlanMapper planMapper;
    @Mock
    private PlanDayMapper planDayMapper;
    @Mock
    private PlanItemMapper planItemMapper;
    @Mock
    private ExerciseMapper exerciseMapper;

    private PlanService service;

    @BeforeEach
    void setUp() {
        service = new PlanService(planMapper, planDayMapper, planItemMapper, exerciseMapper);
        UserContext.set(1L);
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
    void create_首个计划自动启用_保存训练日与动作项() {
        when(planMapper.selectCount(any(Wrapper.class))).thenReturn(0L);
        when(planMapper.insert(any(Plan.class))).thenAnswer(inv -> {
            inv.getArgument(0, Plan.class).setId(10L);
            return 1;
        });
        when(planDayMapper.insert(any(PlanDay.class))).thenAnswer(inv -> {
            inv.getArgument(0, PlanDay.class).setId(20L);
            return 1;
        });
        when(planItemMapper.insert(any(PlanItem.class))).thenReturn(1);

        CreatePlanRequest req = new CreatePlanRequest();
        req.setName("五分化训练");
        req.setFrequencyPerWeek(5);
        CreatePlanRequest.PlanDayRequest day = new CreatePlanRequest.PlanDayRequest();
        day.setName("胸+三头");
        CreatePlanRequest.PlanItemRequest item = new CreatePlanRequest.PlanItemRequest();
        item.setExerciseId(9L);
        item.setSets(4);
        item.setRepsTarget(12);
        day.setItems(List.of(item));
        req.setDays(List.of(day));

        Plan plan = service.create(req);

        assertEquals(10L, plan.getId());
        assertEquals(1L, plan.getUserId());
        assertEquals(1, plan.getIsActive());
        verify(planDayMapper).insert(argThat((PlanDay d) -> d.getDayNo() == 1 && "胸+三头".equals(d.getName())));
        verify(planItemMapper).insert(argThat((PlanItem i) -> i.getPlanDayId() == 20L
                && i.getExerciseId() == 9L && i.getSets() == 4 && i.getRepsTarget() == 12));
    }

    @Test
    void create_已有计划则新计划不自动启用() {
        when(planMapper.selectCount(any(Wrapper.class))).thenReturn(3L);
        when(planMapper.insert(any(Plan.class))).thenAnswer(inv -> {
            inv.getArgument(0, Plan.class).setId(11L);
            return 1;
        });

        Plan plan = service.create(req("三分化"));

        assertEquals(0, plan.getIsActive());
    }

    @Test
    void activate_清除其余计划并启用目标计划() {
        Plan owned = plan(5L, 0);
        when(planMapper.selectById(5L)).thenReturn(owned);

        service.activate(5L);

        verify(planMapper).update(any(Plan.class), any(Wrapper.class));
        verify(planMapper).updateById(argThat((Plan p) -> p.getId() == 5L && p.getIsActive() == 1));
    }

    @Test
    void resolveAndAdvance_按当前训练日选择并轮转() {
        Plan active = plan(5L, 1);
        active.setCurrentDayNo(1);
        when(planMapper.selectOne(any(Wrapper.class))).thenReturn(active);
        when(planMapper.selectById(5L)).thenReturn(active);
        PlanDay day1 = day(20L, 5L, 1, "胸");
        PlanDay day2 = day(21L, 5L, 2, "背");
        when(planDayMapper.selectList(any(Wrapper.class))).thenReturn(List.of(day1, day2));

        PlanService.SessionPlan selected = service.resolveSessionPlan(1L, null, null);
        service.advanceAfterSession(1L, selected.planId(), selected.planDayId());

        assertEquals(20L, selected.planDayId());
        verify(planMapper).updateById(argThat((Plan p) -> p.getId() == 5L && p.getCurrentDayNo() == 2));
    }

    @Test
    void detail_聚合训练日与动作名称() {
        Plan owned = plan(5L, 1);
        when(planMapper.selectById(5L)).thenReturn(owned);
        PlanDay day1 = day(20L, 5L, 1, "胸+三头");
        PlanDay day2 = day(21L, 5L, 2, "背+二头");
        when(planDayMapper.selectList(any(Wrapper.class))).thenReturn(List.of(day1, day2));
        PlanItem item1 = item(30L, 20L, 9L, 4, 12);
        PlanItem item2 = item(31L, 21L, 12L, 3, 8);
        when(planItemMapper.selectList(any(Wrapper.class))).thenReturn(List.of(item1, item2));
        Exercise bench = new Exercise();
        bench.setId(9L);
        bench.setName("杠铃卧推");
        Exercise squat = new Exercise();
        squat.setId(12L);
        squat.setName("深蹲");
        when(exerciseMapper.selectBatchIdsIncludingDeleted(anyCollection())).thenReturn(List.of(bench, squat));

        PlanDetailVO vo = service.detail(5L);

        assertEquals("五分化训练", vo.getName());
        assertEquals(2, vo.getDays().size());
        assertEquals(1, vo.getDays().get(0).getItems().size());
        assertEquals("杠铃卧推", vo.getDays().get(0).getItems().get(0).getExerciseName());
        assertEquals("深蹲", vo.getDays().get(1).getItems().get(0).getExerciseName());
        assertEquals(4, vo.getDays().get(0).getItems().get(0).getSets());
    }

    @Test
    void detail_他人计划抛业务异常() {
        Plan other = plan(5L, 0);
        other.setUserId(99L);
        when(planMapper.selectById(5L)).thenReturn(other);

        assertThrows(BusinessException.class, () -> service.detail(5L));
    }

    @Test
    void delete_级联删除训练日与动作项() {
        Plan owned = plan(5L, 0);
        when(planMapper.selectById(5L)).thenReturn(owned);
        PlanDay day1 = day(20L, 5L, 1, "胸");
        when(planDayMapper.selectList(any(Wrapper.class))).thenReturn(List.of(day1));

        service.delete(5L);

        verify(planItemMapper).delete(any(Wrapper.class));
        verify(planDayMapper).deleteBatchIds(anyCollection());
        verify(planMapper).deleteById(5L);
    }

    @Test
    void deleteActivePlanActivatesRemainingPlan() {
        Plan active = plan(5L, 1);
        Plan remaining = plan(6L, 0);
        when(planMapper.selectById(5L)).thenReturn(active);
        when(planDayMapper.selectList(any(Wrapper.class))).thenReturn(List.of());
        when(planMapper.selectList(any(Wrapper.class))).thenReturn(List.of(remaining));

        service.delete(5L);

        verify(planMapper).updateById(argThat((Plan p) -> p.getId() == 6L && p.getIsActive() == 1));
    }

    // ── activate / update 所有权边界 ──

    @Test
    void activate_他人计划抛404() {
        Plan other = plan(5L, 0);
        other.setUserId(99L);
        when(planMapper.selectById(5L)).thenReturn(other);

        assertThrows(BusinessException.class, () -> service.activate(5L));
        verify(planMapper, never()).updateById(any(Plan.class));
    }

    @Test
    void update_他人计划抛404() {
        Plan other = plan(5L, 0);
        other.setUserId(99L);
        when(planMapper.selectById(5L)).thenReturn(other);

        CreatePlanRequest req = req("新名字");
        assertThrows(BusinessException.class, () -> service.update(5L, req));
        verify(planMapper, never()).updateById(any(Plan.class));
    }

    @Test
    void activate_不存在的计划抛404() {
        when(planMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> service.activate(999L));
        verify(planMapper, never()).updateById(any(Plan.class));
    }

    private CreatePlanRequest req(String name) {
        CreatePlanRequest req = new CreatePlanRequest();
        req.setName(name);
        req.setFrequencyPerWeek(3);
        return req;
    }

    private Plan plan(Long id, int isActive) {
        Plan p = new Plan();
        p.setId(id);
        p.setUserId(1L);
        p.setName("五分化训练");
        p.setIsActive(isActive);
        return p;
    }

    private PlanDay day(Long id, Long planId, int dayNo, String name) {
        PlanDay d = new PlanDay();
        d.setId(id);
        d.setPlanId(planId);
        d.setDayNo(dayNo);
        d.setName(name);
        return d;
    }

    private PlanItem item(Long id, Long planDayId, Long exerciseId, int sets, int reps) {
        PlanItem i = new PlanItem();
        i.setId(id);
        i.setPlanDayId(planDayId);
        i.setExerciseId(exerciseId);
        i.setSets(sets);
        i.setRepsTarget(reps);
        i.setSortOrder(0);
        return i;
    }
}
