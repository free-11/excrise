package com.fitness.modules.exercise;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.fitness.common.BusinessException;
import com.fitness.modules.exercise.dto.CreateExerciseRequest;
import com.fitness.modules.exercise.entity.Exercise;
import com.fitness.modules.exercise.mapper.ExerciseMapper;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExerciseServiceTest {

    @Mock
    private ExerciseMapper exerciseMapper;

    private ExerciseService service;

    @BeforeEach
    void setUp() {
        service = new ExerciseService(exerciseMapper);
        UserContext.set(1L);
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    void create_标记为自定义并归属当前用户() {
        when(exerciseMapper.insert(any(Exercise.class))).thenAnswer(inv -> {
            inv.getArgument(0, Exercise.class).setId(50L);
            return 1;
        });

        CreateExerciseRequest req = new CreateExerciseRequest();
        req.setName("保加利亚分腿蹲");
        req.setCategory("力量");
        req.setMuscleGroup("腿");
        req.setEquipment("哑铃");

        Exercise created = service.create(req);

        assertEquals(50L, created.getId());
        assertEquals("保加利亚分腿蹲", created.getName());
        assertEquals("力量", created.getCategory());
        assertEquals("腿", created.getMuscleGroup());
        assertEquals(1, created.getIsCustom());
        assertEquals(1L, created.getUserId());
    }

    @Test
    void create_空分类肌群使用默认值() {
        when(exerciseMapper.insert(any(Exercise.class))).thenReturn(1);

        CreateExerciseRequest req = new CreateExerciseRequest();
        req.setName("测试动作");

        service.create(req);

        verify(exerciseMapper).insert(argThat((Exercise e) ->
                "训练".equals(e.getCategory()) && "其他".equals(e.getMuscleGroup())));
    }

    @Test
    void list_返回内置与本人自定义() {
        Exercise builtin = exercise(1L, 0, null, "杠铃卧推");
        Exercise mine = exercise(2L, 1, 1L, "保加利亚分腿蹲");
        when(exerciseMapper.selectList(any(Wrapper.class))).thenReturn(List.of(builtin, mine));

        List<Exercise> list = service.list(null, null);

        assertEquals(2, list.size());
        verify(exerciseMapper).selectList(any(Wrapper.class));
    }

    @Test
    void delete_本人自定义动作可删除() {
        Exercise mine = exercise(2L, 1, 1L, "保加利亚分腿蹲");
        when(exerciseMapper.selectById(2L)).thenReturn(mine);

        service.delete(2L);

        verify(exerciseMapper).deleteById(2L);
    }

    @Test
    void delete_他人自定义动作不删除() {
        Exercise other = exercise(2L, 1, 99L, "保加利亚分腿蹲");
        when(exerciseMapper.selectById(2L)).thenReturn(other);

        service.delete(2L);

        verify(exerciseMapper, never()).deleteById(any(Long.class));
    }

    @Test
    void delete_内置动作不删除() {
        Exercise builtin = exercise(1L, 0, null, "杠铃卧推");
        when(exerciseMapper.selectById(1L)).thenReturn(builtin);

        service.delete(1L);

        verify(exerciseMapper, never()).deleteById(any(Long.class));
    }

    @Test
    void create_cardio_defaults_tracking_type_and_updates_own_action() {
        when(exerciseMapper.insert(any(Exercise.class))).thenAnswer(inv -> {
            inv.getArgument(0, Exercise.class).setId(50L);
            return 1;
        });
        CreateExerciseRequest req = new CreateExerciseRequest();
        req.setName("游泳");
        req.setCategory("有氧");
        Exercise created = service.create(req);
        assertEquals("cardio", created.getTrackingType());

        when(exerciseMapper.selectById(50L)).thenReturn(created);
        req.setName("自由泳");
        service.update(50L, req);
        assertEquals("自由泳", created.getName());
        verify(exerciseMapper).updateById(created);
    }

    // ── update 所有权边界 ──

    @Test
    void update_他人自定义动作抛404() {
        Exercise other = exercise(2L, 1, 99L, "别人的动作");
        when(exerciseMapper.selectById(2L)).thenReturn(other);

        CreateExerciseRequest req = new CreateExerciseRequest();
        req.setName("改名字");
        assertThrows(BusinessException.class, () -> service.update(2L, req));
        verify(exerciseMapper, never()).updateById(any(Exercise.class));
    }

    @Test
    void update_内置动作抛404() {
        Exercise builtin = exercise(1L, 0, null, "杠铃卧推");
        when(exerciseMapper.selectById(1L)).thenReturn(builtin);

        CreateExerciseRequest req = new CreateExerciseRequest();
        req.setName("改名字");
        assertThrows(BusinessException.class, () -> service.update(1L, req));
        verify(exerciseMapper, never()).updateById(any(Exercise.class));
    }

    // ── requireAccessible 可见性边界 ──

    @Test
    void requireAccessible_返回可见动作() {
        Exercise builtin = exercise(1L, 0, null, "杠铃卧推");
        builtin.setTrackingType("strength");
        when(exerciseMapper.selectById(1L)).thenReturn(builtin);

        Exercise result = service.requireAccessible(1L);
        assertEquals("杠铃卧推", result.getName());
    }

    @Test
    void requireAccessible_他人自定义动作抛404() {
        Exercise other = exercise(2L, 1, 99L, "别人的自定义");
        when(exerciseMapper.selectById(2L)).thenReturn(other);

        assertThrows(BusinessException.class, () -> service.requireAccessible(2L));
    }

    @Test
    void requireAccessible_不存在的动作抛404() {
        when(exerciseMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> service.requireAccessible(999L));
    }

    // ── normalizeTrackingType 纯函数 ──

    @Test
    void normalizeTrackingType_有氧映射为cardio() {
        assertEquals("cardio", ExerciseService.normalizeTrackingType(null, "有氧"));
    }

    @Test
    void normalizeTrackingType_拉伸映射为stretch() {
        assertEquals("stretch", ExerciseService.normalizeTrackingType(null, "拉伸"));
    }

    @Test
    void normalizeTrackingType_力量映射为strength() {
        assertEquals("strength", ExerciseService.normalizeTrackingType(null, "力量"));
    }

    @Test
    void normalizeTrackingType_合法trackingType优先于category() {
        assertEquals("cardio", ExerciseService.normalizeTrackingType("cardio", "力量"));
        assertEquals("stretch", ExerciseService.normalizeTrackingType("stretch", "有氧"));
    }

    private Exercise exercise(Long id, int isCustom, Long userId, String name) {
        Exercise e = new Exercise();
        e.setId(id);
        e.setName(name);
        e.setIsCustom(isCustom);
        e.setUserId(userId);
        return e;
    }
}
